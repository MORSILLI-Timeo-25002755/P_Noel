package fr.timeoms.characters.creatures;

import java.util.Random;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

/**
 * Lycanthrope du village : il a une force et un facteur d'impétuosité, vit en meute avec un rang ou en solitaire, et peut prendre forme humaine.
 */
public class Lycanthrope extends Creature implements FantasticBeing {
    /** Magie de Noël par défaut à la création. */
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    /** Âge à partir duquel un lycanthrope est adulte. */
    public static final int ADULT_AGE = AgeCategory.ADULT_MIN_AGE;
    /** Hurlement par défaut des lycanthropes. */
    public static final String SPECIES_SOUND = "Aouuuuuuh !";

    /** Force par défaut. */
    public static final int DEFAULT_STRENGTH = 50;
    /** Facteur d'impétuosité par défaut. */
    public static final double DEFAULT_IMPETUOSITY = 1.0;
    /** Facteur d'impétuosité minimal. */
    public static final double MIN_IMPETUOSITY = 0.5;
    /** Facteur d'impétuosité maximal. */
    public static final double MAX_IMPETUOSITY = 2.0;
    /** Points de niveau gagnés ou perdus pour chaque point de facteur de domination. */
    public static final int DOMINATION_LEVEL_WEIGHT = 5;
    /** Probabilité maximale de quitter définitivement le village en se transformant en humain. */
    public static final double MAX_DEPARTURE_PROBABILITY = 0.5;
    /** Niveau à partir duquel la probabilité de départ atteint son maximum. */
    public static final int DEPARTURE_REFERENCE_LEVEL = 200;

    private boolean alive;
    private boolean humanForm;
    private boolean intrusionAuthorized;
    private int strength;
    private int dominationFactor;
    private final double impetuosityFactor;
    private DominationRank rank;
    private Pack pack;
    private boolean dispersalCandidate;

    /**
     * Crée un lycanthrope solitaire, vivant et en forme de loup.
     *
     * @param name nom du personnage
     * @param gender genre du personnage
     * @param age âge en années
     * @param christmasMagic magie de Noël de départ
     * @param strength force, strictement positive
     * @param impetuosityFactor facteur d'impétuosité, entre {@link #MIN_IMPETUOSITY} et {@link #MAX_IMPETUOSITY}
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     * @throws IllegalArgumentException si la force n'est pas strictement positive ou si l'impétuosité est hors limites
     */
    public Lycanthrope(String name, Gender gender, int age, int christmasMagic, int strength,
                       double impetuosityFactor, Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        if (strength <= 0) {
            throw new IllegalArgumentException("La force d'un lycanthrope doit être strictement positive");
        }
        if (impetuosityFactor < MIN_IMPETUOSITY || impetuosityFactor > MAX_IMPETUOSITY) {
            throw new IllegalArgumentException("Le facteur d'impétuosité doit être compris entre "
                    + MIN_IMPETUOSITY + " et " + MAX_IMPETUOSITY);
        }
        this.alive = true;
        this.humanForm = false;
        this.intrusionAuthorized = false;
        this.strength = strength;
        this.dominationFactor = 0;
        this.impetuosityFactor = impetuosityFactor;
        this.rank = null;
        this.pack = null;
    }

    /**
     * Crée un lycanthrope avec la force et l'impétuosité par défaut.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public Lycanthrope(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        this(name, gender, age, christmasMagic, DEFAULT_STRENGTH, DEFAULT_IMPETUOSITY, current, eventBus);
    }

    /**
     * Crée un lycanthrope avec la magie, la force et l'impétuosité par défaut.
     *
     * @param name nom du personnage
     * @param gender genre du personnage
     * @param age âge en années
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public Lycanthrope(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le hurlement par défaut ({@link #SPECIES_SOUND}) */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    /** @return la tranche d'âge du lycanthrope */
    public AgeCategory getAgeCategory() {
        return AgeCategory.fromAge(getAge());
    }

    /** @return {@code true} si le lycanthrope est adulte */
    public boolean isAdult() {
        return getAgeCategory() == AgeCategory.ADULT;
    }

    /** @return la force du lycanthrope */
    public int getStrength() {
        return strength;
    }

    /**
     * Change la force et met à jour la force totale de la meute.
     *
     * @param strength nouvelle force, strictement positive
     * @throws IllegalArgumentException si la force n'est pas strictement positive
     */
    public void setStrength(int strength) {
        if (strength <= 0) {
            throw new IllegalArgumentException("La force d'un lycanthrope doit être strictement positive");
        }
        int oldStrength = this.strength;
        this.strength = strength;
        if (pack != null) {
            pack.onStrengthChanged(oldStrength, strength);
        }
    }

    /** @return le facteur de domination, qui monte avec les victoires et baisse avec les défaites */
    public int getDominationFactor() {
        return dominationFactor;
    }

    /** Augmente le facteur de domination de 1. */
    public void increaseDominationFactor() {
        dominationFactor++;
    }

    /** Diminue le facteur de domination de 1. */
    public void decreaseDominationFactor() {
        dominationFactor--;
    }

    /** @return le facteur d'impétuosité, qui gonfle la force que le lycanthrope croit avoir */
    public double getImpetuosityFactor() {
        return impetuosityFactor;
    }

    /** @return le rang de domination dans la meute, ou {@code null} pour un solitaire */
    public DominationRank getRank() {
        return rank;
    }

    /** @return la meute du lycanthrope, ou {@code null} pour un solitaire */
    public Pack getPack() {
        return pack;
    }

    /** @return {@code true} si le lycanthrope n'a pas de meute */
    public boolean isSolitary() {
        return pack == null;
    }

    // seule la meute rattache ou detache un membre, pour garder ses index a jour
    void attachToPack(Pack pack, DominationRank rank) {
        this.pack = pack;
        this.rank = rank;
    }

    void detachFromPack() {
        this.pack = null;
        this.rank = null;
        this.dispersalCandidate = false;
    }

    /**
     * Change le rang de domination dans la meute et met à jour les compteurs de la meute.
     *
     * @param rank nouveau rang
     * @throws IllegalStateException si le lycanthrope est solitaire
     * @throws IllegalArgumentException si le rang est nul
     */
    public void setRank(DominationRank rank) {
        if (isSolitary()) {
            throw new IllegalStateException(getName() + " est solitaire et n'a pas de rang de domination");
        }
        if (rank == null) {
            throw new IllegalArgumentException("Un membre de meute doit avoir un rang de domination");
        }
        DominationRank oldRank = this.rank;
        this.rank = rank;
        pack.onRankChanged(this, oldRank, rank);
    }

    // un male qui a echoue contre le male alpha pourra partir en solitaire (#24)
    /** @return {@code true} si ce mâle a échoué contre le mâle α et peut partir en solitaire */
    public boolean isDispersalCandidate() {
        return dispersalCandidate;
    }

    /** @param dispersalCandidate {@code true} s'il peut partir en solitaire */
    public void setDispersalCandidate(boolean dispersalCandidate) {
        this.dispersalCandidate = dispersalCandidate;
    }

    /**
     * Quitte la meute et devient solitaire.
     *
     * @return {@code false} s'il était déjà solitaire
     */
    public boolean leavePack() {
        if (isSolitary()) {
            return false;
        }
        pack.removeLycanthrope(this);
        logEvent(EventType.INFO, getName() + " quitte sa meute et devient solitaire.");
        return true;
    }

    /** @return le niveau : bonus d'âge, force, facteur de domination pondéré et bonus de rang, jamais négatif */
    public int getLevel() {
        int rankBonus = isSolitary() ? 0 : rank.getLevelBonus();
        int level = getAgeCategory().getLevelBonus() + strength
                + dominationFactor * DOMINATION_LEVEL_WEIGHT + rankBonus;
        return Math.max(0, level);
    }

    /** @return {@code true} si le lycanthrope est vivant */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Change l'état vivant/mort. Un lycanthrope qui meurt quitte son bâtiment.
     *
     * @param alive {@code false} pour le faire mourir
     */
    public void setAlive(boolean alive) {
        this.alive = alive;
        if (!alive) {
            leaveCurrentBuilding();
        }
    }

    /** @return {@code true} s'il a actuellement la forme humaine */
    public boolean isHumanForm() {
        return humanForm;
    }

    /** Prend la forme humaine. Sans effet s'il est mort ou déjà humain. */
    public void transformToHuman() {
        if (!alive || humanForm) {
            return;
        }
        this.humanForm = true;
        logEvent(EventType.INFO, getName() + " se transforme en humain.");
    }

    // plus son niveau est haut, mieux il maitrise sa forme humaine et plus il a de chances de partir pour de bon
    /**
     * @return la probabilité de partir pour de bon quand il se transforme, d'autant plus forte que son niveau est haut (au plus {@link #MAX_DEPARTURE_PROBABILITY})
     */
    public double getDepartureProbability() {
        double mastery = Math.min(1.0, (double) getLevel() / DEPARTURE_REFERENCE_LEVEL);
        return mastery * MAX_DEPARTURE_PROBABILITY;
    }

    // renvoie vrai s'il quitte la meute et l'enclos (equivalent a sa mort), sinon il reste en forme humaine
    /**
     * Prend la forme humaine et peut décider de quitter pour de bon la meute et le village.
     *
     * @param random source de hasard
     * @return {@code true} s'il a quitté le village, {@code false} s'il reste en forme humaine ou s'il est mort
     */
    public boolean transformIntoHuman(Random random) {
        if (!alive || random == null) {
            return false;
        }
        transformToHuman();
        if (random.nextDouble() >= getDepartureProbability()) {
            return false;
        }
        if (pack != null) {
            pack.handleDeparture(this);
        }
        removeFromSimulation();
        alive = false;
        logEvent(EventType.WARNING, getName() + " a choisi de vivre parmi les humains et quitte le village.");
        return true;
    }

    /** Reprend la forme de lycanthrope. Sans effet s'il est mort ou déjà sous cette forme. */
    public void transformToLycanthrope() {
        if (!alive || !humanForm) {
            return;
        }
        this.humanForm = false;
        logEvent(EventType.INFO, getName() + " reprend sa forme de lycanthrope.");
    }

    /**
     * @param intrusionAuthorized {@code true} pour l'autoriser à entrer dans les bâtiments des humanoïdes sous sa forme de loup
     */
    public void setIntrusionAuthorized(boolean intrusionAuthorized) {
        this.intrusionAuthorized = intrusionAuthorized;
    }

    // Condition d'accès aux bâtiments réservés aux humanoïdes (transformation humaine ou intrusion autorisée)
    /** @return {@code true} s'il est vivant et en forme humaine ou autorisé à s'introduire */
    public boolean canAccessHumanoidBuildings() {
        return alive && (humanForm || intrusionAuthorized);
    }

    // Passerelle hurlement : makeSound()/emitSound() s'articulent avec le système de hurlements
    // le mediateur tient le journal, ici on note seulement que le lycanthrope fait du bruit
    /**
     * Prépare un hurlement en marquant le lycanthrope comme bruyant. Le journal est tenu par le médiateur.
     *
     * @return {@code false} s'il est mort
     */
    public boolean startHowling() {
        if (!alive) {
            return false;
        }
        markNoisy();
        return true;
    }

    /**
     * Hurle avec le hurlement par défaut.
     *
     * @return le hurlement, ou une chaîne vide s'il est mort
     */
    public String howl() {
        return howl(SPECIES_SOUND);
    }

    /**
     * Hurle avec le message donné et l'écrit dans le journal.
     *
     * @param howlMessage message à hurler, ou {@code null} / vide pour le hurlement par défaut
     * @return le hurlement, ou une chaîne vide s'il est mort
     */
    public String howl(String howlMessage) {
        if (!alive) {
            return "";
        }
        String message = (howlMessage == null || howlMessage.isBlank()) ? SPECIES_SOUND : howlMessage;
        markNoisy();
        logEvent(EventType.INFO, getName() + " hurle : « " + message + " »");
        return message;
    }

    /** @return le hurlement par défaut : un lycanthrope émet son cri en hurlant */
    @Override
    public String emitSound() {
        return howl();
    }

    // Un lycanthrope ne peut entendre un hurlement que s'il est vivant et ne se repose pas
    /** @return {@code true} s'il est vivant et ne se repose pas */
    public boolean canHearHowl() {
        return alive && !isResting();
    }

    /**
     * Entend le hurlement d'un autre lycanthrope et le note dans le journal.
     *
     * @param sender le lycanthrope qui hurle
     * @param howlMessage le message entendu, ou {@code null} / vide pour le hurlement par défaut
     * @return {@code true} s'il l'a entendu, {@code false} s'il ne peut pas l'entendre ou si l'émetteur est nul ou lui-même
     */
    public boolean hearHowl(Lycanthrope sender, String howlMessage) {
        if (!canHearHowl() || sender == null || sender == this) {
            return false;
        }
        String message = (howlMessage == null || howlMessage.isBlank()) ? SPECIES_SOUND : howlMessage;
        logEvent(EventType.INFO,
                getName() + " entend le hurlement de " + sender.getName() + " : « " + message + " »");
        return true;
    }

    /** @return un texte avec les caractéristiques du lycanthrope */
    @Override
    public String toString() {
        return "Lycanthrope{" +
                "name='" + getName() + '\'' +
                ", gender=" + getGender() +
                ", age=" + getAge() +
                ", ageCategory=" + getAgeCategory().getDisplayName() +
                ", strength=" + strength +
                ", dominationFactor=" + dominationFactor +
                ", rank=" + (isSolitary() ? "solitaire" : rank) +
                ", level=" + getLevel() +
                ", impetuosity=" + impetuosityFactor +
                ", christmasMagic=" + getChristmasMagic() +
                ", alive=" + alive +
                ", humanForm=" + humanForm +
                '}';
    }
}
