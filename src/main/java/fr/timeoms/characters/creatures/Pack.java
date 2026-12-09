package fr.timeoms.characters.creatures;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import fr.timeoms.characters.Gender;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.util.Sorting;

/** Meute de lycanthropes : une hiérarchie de rangs, un couple α, une force totale et la reproduction. */
public class Pack {
    // un adulte plus faible que 60% de la force moyenne devient omega
    /** Part de la force moyenne en dessous de laquelle un adulte devient ω. */
    public static final double OMEGA_STRENGTH_RATIO = 0.6;
    /** Facteur de domination en dessous duquel un membre perd peu à peu un rang. */
    public static final int DECAY_THRESHOLD = -3;
    /** Probabilité qu'un ω ou un mâle battu par l'α quitte la meute à chaque tour. */
    public static final double DISPERSAL_PROBABILITY = 0.25;

    private final String name;
    private final Set<Lycanthrope> members = new LinkedHashSet<>();
    // nombre de membres par rang et par sexe, tenu a jour a chaque changement pour repondre en O(1)
    private final Map<DominationRank, EnumMap<Gender, Integer>> rankIndex = new EnumMap<>(DominationRank.class);
    private final SimulationEventBus eventBus;
    private int totalStrength;
    private Lycanthrope alphaMale;
    private Lycanthrope alphaFemale;
    private AlphaCouple alphaCouple;

    /**
     * Crée une meute vide.
     *
     * @param name nom de la meute, non vide
     * @param eventBus journal de la simulation, ou {@code null}
     * @throws IllegalArgumentException si le nom est vide
     */
    public Pack(String name, SimulationEventBus eventBus) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de la meute ne peut pas être vide");
        }
        this.name = name.trim();
        this.eventBus = eventBus;
        for (DominationRank rank : DominationRank.values()) {
            EnumMap<Gender, Integer> byGender = new EnumMap<>(Gender.class);
            for (Gender gender : Gender.values()) {
                byGender.put(gender, 0);
            }
            rankIndex.put(rank, byGender);
        }
    }

    /**
     * Ajoute un solitaire à la meute avec le rang donné.
     *
     * @param lycan le lycanthrope à ajouter
     * @param rank son rang de départ
     * @return {@code false} si l'un des deux est nul ou si le lycanthrope a déjà une meute
     */
    public boolean addLycanthrope(Lycanthrope lycan, DominationRank rank) {
        if (lycan == null || rank == null || !lycan.isSolitary()) {
            return false;
        }
        members.add(lycan);
        lycan.attachToPack(this, rank);
        updateIndex(rank, lycan.getGender(), 1);
        totalStrength += lycan.getStrength();
        return true;
    }

    /**
     * Retire un membre de la meute, qui devient solitaire. Si c'était un α, le couple α est défait.
     *
     * @param lycan le membre à retirer
     * @return {@code false} s'il n'est pas dans la meute
     */
    public boolean removeLycanthrope(Lycanthrope lycan) {
        if (lycan == null || !members.remove(lycan)) {
            return false;
        }
        updateIndex(lycan.getRank(), lycan.getGender(), -1);
        totalStrength -= lycan.getStrength();
        if (lycan == alphaMale) {
            alphaMale = null;
            alphaCouple = null;
        }
        if (lycan == alphaFemale) {
            alphaFemale = null;
            alphaCouple = null;
        }
        lycan.detachFromPack();
        return true;
    }

    void onRankChanged(Lycanthrope lycan, DominationRank oldRank, DominationRank newRank) {
        updateIndex(oldRank, lycan.getGender(), -1);
        updateIndex(newRank, lycan.getGender(), 1);
    }

    void onStrengthChanged(int oldStrength, int newStrength) {
        totalStrength += newStrength - oldStrength;
    }

    private void updateIndex(DominationRank rank, Gender gender, int delta) {
        rankIndex.get(rank).merge(gender, delta, Integer::sum);
    }

    /**
     * Reconstruit toute la hiérarchie : chacun repart ω, le mâle adulte le plus fort devient α avec sa femelle, les autres sont classés par niveau et les adultes faibles redeviennent ω.
     *
     * @param lycanthropes lycanthropes à ajouter avant de classer, ou {@code null}
     */
    public void createHierarchy(Collection<Lycanthrope> lycanthropes) {
        if (lycanthropes != null) {
            for (Lycanthrope lycan : lycanthropes) {
                addLycanthrope(lycan, DominationRank.OMEGA);
            }
        }
        // tout le monde repart de omega pour que le classement ne depende que du merite
        for (Lycanthrope lycan : members) {
            lycan.setRank(DominationRank.OMEGA);
        }
        alphaMale = null;
        alphaFemale = null;
        alphaCouple = null;

        Lycanthrope strongestMale = strongestAdult(Gender.MALE);
        if (strongestMale != null) {
            constituteAlphaCouple(strongestMale);
        }
        for (Gender gender : Gender.values()) {
            rankByLevel(gender);
        }
        declareOmegas();
        logEvent(EventType.INFO, "Nouvelle hiérarchie pour la meute " + name + " (" + members.size() + " membres).");
    }

    // beta, gamma, ... par niveau decroissant, un classement par sexe
    private void rankByLevel(Gender gender) {
        List<Lycanthrope> others = new ArrayList<>();
        for (Lycanthrope lycan : members) {
            if (lycan.getGender() == gender && !isAlpha(lycan)) {
                others.add(lycan);
            }
        }
        // tri fusion stable : deux loups de meme niveau gardent leur ordre d'arrivee
        others = Sorting.mergeSort(others, Comparator.comparingInt(Lycanthrope::getLevel).reversed());
        DominationRank rank = DominationRank.BETA;
        for (Lycanthrope lycan : others) {
            lycan.setRank(rank);
            rank = rank.nextLowerRank();
        }
    }

    /**
     * Fait du mâle donné le mâle α et choisit la femelle α. L'ancien couple est rétrogradé.
     *
     * @param newAlphaMale un mâle adulte de la meute
     * @return {@code false} s'il n'est pas éligible, {@code true} sinon (y compris s'il était déjà α)
     */
    public boolean constituteAlphaCouple(Lycanthrope newAlphaMale) {
        if (newAlphaMale == null || !members.contains(newAlphaMale)
                || newAlphaMale.getGender() != Gender.MALE || !newAlphaMale.isAdult()) {
            return false;
        }
        if (newAlphaMale == alphaMale) {
            return true;
        }
        Lycanthrope oldMale = alphaMale;
        Lycanthrope oldFemale = alphaFemale;
        DominationRank challengerRank = newAlphaMale.getRank();

        newAlphaMale.setRank(DominationRank.ALPHA);
        alphaMale = newAlphaMale;
        if (oldMale != null && oldMale.getRank() == DominationRank.ALPHA) {
            oldMale.setRank(challengerRank == DominationRank.ALPHA ? DominationRank.BETA : challengerRank);
        }

        boolean firstCouple = oldMale == null && oldFemale == null;
        // la femelle dechue prend le rang de son ancien conjoint
        if (oldFemale != null) {
            oldFemale.setRank(oldMale != null ? oldMale.getRank() : DominationRank.BETA);
        }
        alphaFemale = null;
        // a la creation on prend la plus forte, apres une destitution celle qui a le meilleur niveau
        Lycanthrope female = firstCouple ? strongestAdult(Gender.FEMALE) : bestLevelAdult(Gender.FEMALE);
        if (female != null) {
            female.setRank(DominationRank.ALPHA);
            alphaFemale = female;
        }
        alphaCouple = alphaFemale == null ? null : new AlphaCouple(alphaMale, alphaFemale);
        logEvent(EventType.INFO, "Couple α de la meute " + name + " : " + alphaMale.getName()
                + (alphaFemale == null ? " (sans femelle)" : " et " + alphaFemale.getName()) + ".");
        return true;
    }

    private Lycanthrope strongestAdult(Gender gender) {
        Lycanthrope best = null;
        for (Lycanthrope lycan : members) {
            if (lycan.getGender() == gender && lycan.isAdult()
                    && (best == null || lycan.getStrength() > best.getStrength())) {
                best = lycan;
            }
        }
        return best;
    }

    private Lycanthrope bestLevelAdult(Gender gender) {
        Lycanthrope best = null;
        for (Lycanthrope lycan : members) {
            if (lycan.getGender() == gender && lycan.isAdult()
                    && (best == null || lycan.getLevel() > best.getLevel())) {
                best = lycan;
            }
        }
        return best;
    }

    /**
     * Déclare ω les adultes non α dont la force est sous le seuil de {@link #OMEGA_STRENGTH_RATIO} fois la force moyenne.
     *
     * @return les lycanthropes qui viennent de devenir ω
     */
    public List<Lycanthrope> declareOmegas() {
        List<Lycanthrope> omegas = new ArrayList<>();
        double threshold = getAverageStrength() * OMEGA_STRENGTH_RATIO;
        for (Lycanthrope lycan : members) {
            if (lycan.isAdult() && !isAlpha(lycan) && lycan.getRank() != DominationRank.OMEGA
                    && lycan.getStrength() < threshold) {
                lycan.setRank(DominationRank.OMEGA);
                omegas.add(lycan);
                logEvent(EventType.INFO, lycan.getName() + " devient l'ω de la meute " + name + ".");
            }
        }
        return omegas;
    }

    /**
     * Fait descendre d'un rang les membres dont le facteur de domination est trop bas. Les α, les ω et le dernier de son sexe à son rang sont épargnés.
     *
     * @return les lycanthropes rétrogradés
     */
    public List<Lycanthrope> decreaseRanksNaturally() {
        List<Lycanthrope> demoted = new ArrayList<>();
        for (Lycanthrope lycan : List.copyOf(members)) {
            DominationRank rank = lycan.getRank();
            if (rank == DominationRank.ALPHA || rank == DominationRank.OMEGA
                    || lycan.getDominationFactor() >= DECAY_THRESHOLD || isLastOfGenderAtRank(lycan)) {
                continue;
            }
            DominationRank lower = rank.nextLowerRank();
            if (lower != rank) {
                lycan.setRank(lower);
                demoted.add(lycan);
                logEvent(EventType.INFO, lycan.getName() + " perd un rang et passe " + lower + ".");
            }
        }
        return demoted;
    }

    // de temps en temps les omegas et les males battus par l'alpha partent en solitaires
    /**
     * Fait partir en solitaires, au hasard, des ω et des mâles battus par l'α.
     *
     * @param random source de hasard
     * @return les lycanthropes qui ont quitté la meute
     */
    public List<Lycanthrope> disperseOutcasts(Random random) {
        List<Lycanthrope> dispersed = new ArrayList<>();
        if (random == null) {
            return dispersed;
        }
        for (Lycanthrope lycan : List.copyOf(members)) {
            boolean outcast = lycan.getRank() == DominationRank.OMEGA || lycan.isDispersalCandidate();
            if (outcast && random.nextDouble() < DISPERSAL_PROBABILITY && lycan.leavePack()) {
                dispersed.add(lycan);
            }
        }
        return dispersed;
    }

    // un membre part pour de bon : on reconstruit le couple alpha pour ne jamais laisser de couple fantome
    /**
     * Retire un membre qui part pour de bon et refait le couple α si c'était un α. S'il n'y a plus de couple possible, la meute se dissout.
     *
     * @param lycan le membre qui part
     */
    public void handleDeparture(Lycanthrope lycan) {
        boolean wasAlphaMale = lycan == alphaMale;
        boolean wasAlphaFemale = lycan == alphaFemale;
        if (!removeLycanthrope(lycan)) {
            return;
        }
        if (wasAlphaMale || wasAlphaFemale) {
            Lycanthrope male = wasAlphaMale ? strongestAdult(Gender.MALE) : alphaMale;
            Lycanthrope female = wasAlphaFemale ? bestLevelAdult(Gender.FEMALE) : alphaFemale;
            if (male == null || female == null) {
                logEvent(EventType.WARNING, "La meute " + name + " n'a plus de couple possible et se disperse.");
                dissolve();
                return;
            }
            if (wasAlphaMale) {
                constituteAlphaCouple(male);
            } else {
                female.setRank(DominationRank.ALPHA);
                alphaFemale = female;
                alphaCouple = new AlphaCouple(alphaMale, alphaFemale);
                logEvent(EventType.INFO, female.getName() + " devient la femelle α de la meute " + name + ".");
            }
        }
        declareOmegas();
    }

    /**
     * Dissout la meute : tous ses membres deviennent solitaires.
     *
     * @return les anciens membres
     */
    public List<Lycanthrope> dissolve() {
        List<Lycanthrope> solitaries = new ArrayList<>(members);
        for (Lycanthrope lycan : solitaries) {
            removeLycanthrope(lycan);
        }
        return solitaries;
    }

    /**
     * @param lycan le lycanthrope testé
     * @return {@code true} s'il est le mâle ou la femelle α
     */
    public boolean isAlpha(Lycanthrope lycan) {
        return lycan != null && (lycan == alphaMale || lycan == alphaFemale);
    }

    /**
     * @param rank le rang
     * @param gender le genre
     * @return le nombre de membres de ce rang et de ce genre, 0 si l'un est nul
     */
    public int countAt(DominationRank rank, Gender gender) {
        if (rank == null || gender == null) {
            return 0;
        }
        return rankIndex.get(rank).get(gender);
    }

    /**
     * @param rank le rang
     * @return {@code true} si au moins un membre a ce rang
     */
    public boolean hasRank(DominationRank rank) {
        for (Gender gender : Gender.values()) {
            if (countAt(rank, gender) > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param lycan le lycanthrope testé
     * @return {@code true} s'il est dans la meute et seul de son genre à son rang
     */
    public boolean isLastOfGenderAtRank(Lycanthrope lycan) {
        return members.contains(lycan) && countAt(lycan.getRank(), lycan.getGender()) == 1;
    }

    /** @return la force moyenne des membres, 0 si la meute est vide */
    public double getAverageStrength() {
        return members.isEmpty() ? 0 : (double) totalStrength / members.size();
    }

    /** @return la force cumulée des membres */
    public int getTotalStrength() {
        return totalStrength;
    }

    // membres ranges de alpha a omega, par paquets de rang (pas de tri)
    /** @return les membres rangés de α à ω */
    public List<Lycanthrope> getMembersByRank() {
        Map<DominationRank, List<Lycanthrope>> buckets = new EnumMap<>(DominationRank.class);
        for (Lycanthrope lycan : members) {
            buckets.computeIfAbsent(lycan.getRank(), r -> new ArrayList<>()).add(lycan);
        }
        List<Lycanthrope> ordered = new ArrayList<>(members.size());
        for (List<Lycanthrope> bucket : buckets.values()) {
            ordered.addAll(bucket);
        }
        return ordered;
    }

    /** @return le nom de la meute */
    public String getName() {
        return name;
    }

    /** @return les membres de la meute, en lecture seule */
    public Set<Lycanthrope> getMembers() {
        return Collections.unmodifiableSet(members);
    }

    /** @return le nombre de membres */
    public int size() {
        return members.size();
    }

    /** @return {@code true} si la meute n'a aucun membre */
    public boolean isEmpty() {
        return members.isEmpty();
    }

    /** @return le mâle α, ou {@code null} s'il n'y en a pas */
    public Lycanthrope getAlphaMale() {
        return alphaMale;
    }

    /** @return la femelle α, ou {@code null} s'il n'y en a pas */
    public Lycanthrope getAlphaFemale() {
        return alphaFemale;
    }

    /** @return le couple α, ou {@code null} s'il n'y en a pas */
    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    /** @return {@code true} si la meute a un couple α */
    public boolean hasAlphaCouple() {
        return alphaCouple != null;
    }

    // seul le couple alpha a le droit de se reproduire
    /**
     * Fait se reproduire le couple α, seul autorisé, pendant la saison des amours.
     *
     * @param matingSeason {@code true} en saison des amours
     * @param random source de hasard
     * @return les louveteaux nés, liste vide s'il n'y a pas de couple α
     */
    public List<Lycanthrope> reproduce(boolean matingSeason, Random random) {
        return reproduce(matingSeason, random, Integer.MAX_VALUE);
    }

    /**
     * Comme {@link #reproduce(boolean, Random)}, avec une limite sur le nombre de louveteaux.
     *
     * @param matingSeason {@code true} en saison des amours
     * @param random source de hasard
     * @param maxCubs nombre maximal de louveteaux (place restante dans le village)
     * @return les louveteaux nés, liste vide s'il n'y a pas de couple α
     */
    public List<Lycanthrope> reproduce(boolean matingSeason, Random random, int maxCubs) {
        if (!hasAlphaCouple()) {
            return List.of();
        }
        return alphaCouple.reproduce(this, matingSeason, random, maxCubs);
    }

    /** @return le journal de la simulation, ou {@code null} */
    public SimulationEventBus getEventBus() {
        return eventBus;
    }

    /** @return une ligne par membre, de α à ω */
    public String describeMembers() {
        StringBuilder sb = new StringBuilder();
        for (Lycanthrope lycan : getMembersByRank()) {
            sb.append(lycan).append('\n');
        }
        return sb.toString();
    }

    private void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }

    /** @return un texte avec le nom, l'effectif, les α et la force moyenne de la meute */
    @Override
    public String toString() {
        return "Pack{" +
                "name='" + name + '\'' +
                ", members=" + members.size() +
                ", alphaMale=" + (alphaMale == null ? "aucun" : alphaMale.getName()) +
                ", alphaFemale=" + (alphaFemale == null ? "aucune" : alphaFemale.getName()) +
                ", averageStrength=" + String.format("%.1f", getAverageStrength()) +
                '}';
    }
}
