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

public class Pack {
    // un adulte plus faible que 60% de la force moyenne devient omega
    public static final double OMEGA_STRENGTH_RATIO = 0.6;
    public static final int DECAY_THRESHOLD = -3;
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

    public List<Lycanthrope> dissolve() {
        List<Lycanthrope> solitaries = new ArrayList<>(members);
        for (Lycanthrope lycan : solitaries) {
            removeLycanthrope(lycan);
        }
        return solitaries;
    }

    public boolean isAlpha(Lycanthrope lycan) {
        return lycan != null && (lycan == alphaMale || lycan == alphaFemale);
    }

    public int countAt(DominationRank rank, Gender gender) {
        if (rank == null || gender == null) {
            return 0;
        }
        return rankIndex.get(rank).get(gender);
    }

    public boolean hasRank(DominationRank rank) {
        for (Gender gender : Gender.values()) {
            if (countAt(rank, gender) > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isLastOfGenderAtRank(Lycanthrope lycan) {
        return members.contains(lycan) && countAt(lycan.getRank(), lycan.getGender()) == 1;
    }

    public double getAverageStrength() {
        return members.isEmpty() ? 0 : (double) totalStrength / members.size();
    }

    public int getTotalStrength() {
        return totalStrength;
    }

    // membres ranges de alpha a omega, par paquets de rang (pas de tri)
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

    public String getName() {
        return name;
    }

    public Set<Lycanthrope> getMembers() {
        return Collections.unmodifiableSet(members);
    }

    public int size() {
        return members.size();
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    public Lycanthrope getAlphaMale() {
        return alphaMale;
    }

    public Lycanthrope getAlphaFemale() {
        return alphaFemale;
    }

    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    public boolean hasAlphaCouple() {
        return alphaCouple != null;
    }

    // seul le couple alpha a le droit de se reproduire
    public List<Lycanthrope> reproduce(boolean matingSeason, Random random) {
        return reproduce(matingSeason, random, Integer.MAX_VALUE);
    }

    public List<Lycanthrope> reproduce(boolean matingSeason, Random random, int maxCubs) {
        if (!hasAlphaCouple()) {
            return List.of();
        }
        return alphaCouple.reproduce(this, matingSeason, random, maxCubs);
    }

    public SimulationEventBus getEventBus() {
        return eventBus;
    }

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
