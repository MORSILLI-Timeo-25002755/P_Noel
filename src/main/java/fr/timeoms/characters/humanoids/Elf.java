package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public class Elf extends Humanoid implements Workable, Entertainable, FantasticBeing {
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    public static final int DEFAULT_PRANKSTER_DURATION = 3;
    public static final String SPECIES_SOUND = "Jingle-jangle ! Au travail les amis !";
    public static final String PRANKSTER_SOUND = "Hi hi hi ! Préparez-vous à une farce !";

    private Building workLocation;
    private int pranksterTurnsRemaining;

    public Elf(String name, Gender gender, int age, int christmasMagic,
               Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.workLocation = current;
        this.pranksterTurnsRemaining = 0;
    }

    public Elf(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return isPrankster() ? PRANKSTER_SOUND : SPECIES_SOUND;
    }

    @Override
    public Building getWorkLocation() {
        return workLocation;
    }

    @Override
    public void setWorkLocation(Building workLocation) {
        this.workLocation = workLocation;
    }

    public boolean isPrankster() {
        return pranksterTurnsRemaining > 0;
    }

    public int getPranksterTurnsRemaining() {
        return pranksterTurnsRemaining;
    }

    public void transformIntoPrankster() {
        transformIntoPrankster(DEFAULT_PRANKSTER_DURATION);
    }

    public void transformIntoPrankster(int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException("La durée de transformation en lutin farceur doit être positive");
        }
        this.pranksterTurnsRemaining = turns;
        logEvent(EventType.INFO,
                getName() + " se transforme en lutin farceur pour " + turns + " tour(s) !");
    }

    public void onTurnElapsed() {
        if (pranksterTurnsRemaining > 0) {
            pranksterTurnsRemaining--;
            if (pranksterTurnsRemaining == 0) {
                logEvent(EventType.INFO, getName() + " redevient un lutin normal.");
            }
        }
    }

    // Fait une farce (en quantité illimitée) affectant les autres occupants éveillés du même bâtiment
    public boolean makePrank(Prank prank) {
        if (prank == null) {
            return false;
        }
        if (!isPrankster()) {
            logEvent(EventType.WARNING, getName() + " n'est pas un lutin farceur et ne peut pas faire de farce.");
            return false;
        }
        if (isResting() || isExhausted()) {
            logEvent(EventType.WARNING, getName() + " ne peut pas faire de farce en étant au repos ou épuisé.");
            return false;
        }
        Building currentBuilding = getCurrentBuilding();
        if (currentBuilding == null) {
            return false;
        }

        for (Character other : currentBuilding.getCharacters()) {
            if (other.equals(this) || other.isResting()) {
                continue;
            }
            if (other instanceof Humanoid humanoid) {
                if (!humanoid.isWorking()) {
                    humanoid.increaseMagic(prank.getHumanoidMagicBonus());
                }
            } else if (other instanceof Creature creature) {
                creature.decreaseMagic(prank.getCreatureMagicPenalty());
            }
        }

        logEvent(EventType.INFO,
                getName() + " fait la farce « " + prank.getDisplayName() + " » ("
                        + prank.getDescription() + ") dans " + currentBuilding.getName() + ".");
        return true;
    }
}
