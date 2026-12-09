package fr.timeoms.characters.creatures;

import java.util.Random;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public class Lycanthrope extends Creature implements FantasticBeing {
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    public static final int ADULT_AGE = AgeCategory.ADULT_MIN_AGE;
    public static final String SPECIES_SOUND = "Aouuuuuuh !";

    public static final int DEFAULT_STRENGTH = 50;
    public static final double DEFAULT_IMPETUOSITY = 1.0;
    public static final double MIN_IMPETUOSITY = 0.5;
    public static final double MAX_IMPETUOSITY = 2.0;
    public static final int DOMINATION_LEVEL_WEIGHT = 5;
    public static final double MAX_DEPARTURE_PROBABILITY = 0.5;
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

    public Lycanthrope(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        this(name, gender, age, christmasMagic, DEFAULT_STRENGTH, DEFAULT_IMPETUOSITY, current, eventBus);
    }

    public Lycanthrope(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    public AgeCategory getAgeCategory() {
        return AgeCategory.fromAge(getAge());
    }

    public boolean isAdult() {
        return getAgeCategory() == AgeCategory.ADULT;
    }

    public int getStrength() {
        return strength;
    }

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

    public int getDominationFactor() {
        return dominationFactor;
    }

    public void increaseDominationFactor() {
        dominationFactor++;
    }

    public void decreaseDominationFactor() {
        dominationFactor--;
    }

    public double getImpetuosityFactor() {
        return impetuosityFactor;
    }

    public DominationRank getRank() {
        return rank;
    }

    public Pack getPack() {
        return pack;
    }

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
    public boolean isDispersalCandidate() {
        return dispersalCandidate;
    }

    public void setDispersalCandidate(boolean dispersalCandidate) {
        this.dispersalCandidate = dispersalCandidate;
    }

    public boolean leavePack() {
        if (isSolitary()) {
            return false;
        }
        pack.removeLycanthrope(this);
        logEvent(EventType.INFO, getName() + " quitte sa meute et devient solitaire.");
        return true;
    }

    public int getLevel() {
        int rankBonus = isSolitary() ? 0 : rank.getLevelBonus();
        int level = getAgeCategory().getLevelBonus() + strength
                + dominationFactor * DOMINATION_LEVEL_WEIGHT + rankBonus;
        return Math.max(0, level);
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
        if (!alive) {
            leaveCurrentBuilding();
        }
    }

    public boolean isHumanForm() {
        return humanForm;
    }

    public void transformToHuman() {
        if (!alive || humanForm) {
            return;
        }
        this.humanForm = true;
        logEvent(EventType.INFO, getName() + " se transforme en humain.");
    }

    // plus son niveau est haut, mieux il maitrise sa forme humaine et plus il a de chances de partir pour de bon
    public double getDepartureProbability() {
        double mastery = Math.min(1.0, (double) getLevel() / DEPARTURE_REFERENCE_LEVEL);
        return mastery * MAX_DEPARTURE_PROBABILITY;
    }

    // renvoie vrai s'il quitte la meute et l'enclos (equivalent a sa mort), sinon il reste en forme humaine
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

    public void transformToLycanthrope() {
        if (!alive || !humanForm) {
            return;
        }
        this.humanForm = false;
        logEvent(EventType.INFO, getName() + " reprend sa forme de lycanthrope.");
    }

    public void setIntrusionAuthorized(boolean intrusionAuthorized) {
        this.intrusionAuthorized = intrusionAuthorized;
    }

    // Condition d'accès aux bâtiments réservés aux humanoïdes (transformation humaine ou intrusion autorisée)
    public boolean canAccessHumanoidBuildings() {
        return alive && (humanForm || intrusionAuthorized);
    }

    // Passerelle hurlement : makeSound()/emitSound() s'articulent avec le système de hurlements
    // le mediateur tient le journal, ici on note seulement que le lycanthrope fait du bruit
    public boolean startHowling() {
        if (!alive) {
            return false;
        }
        markNoisy();
        return true;
    }

    public String howl() {
        return howl(SPECIES_SOUND);
    }

    public String howl(String howlMessage) {
        if (!alive) {
            return "";
        }
        String message = (howlMessage == null || howlMessage.isBlank()) ? SPECIES_SOUND : howlMessage;
        markNoisy();
        logEvent(EventType.INFO, getName() + " hurle : « " + message + " »");
        return message;
    }

    @Override
    public String emitSound() {
        return howl();
    }

    // Un lycanthrope ne peut entendre un hurlement que s'il est vivant et ne se repose pas
    public boolean canHearHowl() {
        return alive && !isResting();
    }

    public boolean hearHowl(Lycanthrope sender, String howlMessage) {
        if (!canHearHowl() || sender == null || sender == this) {
            return false;
        }
        String message = (howlMessage == null || howlMessage.isBlank()) ? SPECIES_SOUND : howlMessage;
        logEvent(EventType.INFO,
                getName() + " entend le hurlement de " + sender.getName() + " : « " + message + " »");
        return true;
    }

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
