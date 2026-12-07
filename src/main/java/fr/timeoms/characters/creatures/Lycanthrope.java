package fr.timeoms.characters.creatures;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public class Lycanthrope extends Creature implements FantasticBeing {
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    public static final int ADULT_AGE = 18;
    public static final String SPECIES_SOUND = "Aouuuuuuh !";

    private boolean alive;
    private boolean humanForm;
    private boolean intrusionAuthorized;
    private boolean solitary;

    public Lycanthrope(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.alive = true;
        this.humanForm = false;
        this.intrusionAuthorized = false;
        this.solitary = true;
    }

    public Lycanthrope(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return SPECIES_SOUND;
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

    public boolean isAdult() {
        return getAge() >= ADULT_AGE;
    }

    public boolean isSolitary() {
        return solitary;
    }

    public void setSolitary(boolean solitary) {
        this.solitary = solitary;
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
}
