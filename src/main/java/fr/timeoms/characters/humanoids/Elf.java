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

/** Lutin : il travaille, divertit et peut se transformer en lutin farceur pendant quelques tours. */
public class Elf extends Humanoid implements Workable, Entertainable, FantasticBeing {
    /** Magie de Noël de départ d'un lutin. */
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    /** Nombre de tours passés en lutin farceur par défaut. */
    public static final int DEFAULT_PRANKSTER_DURATION = 3;
    /** Cri du lutin normal. */
    public static final String SPECIES_SOUND = "Jingle-jangle ! Au travail les amis !";
    /** Cri du lutin farceur. */
    public static final String PRANKSTER_SOUND = "Hi hi hi ! Préparez-vous à une farce !";

    private Building workLocation;
    private int pranksterTurnsRemaining;

    /**
     * Crée un lutin avec une magie de Noël de départ choisie.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public Elf(String name, Gender gender, int age, int christmasMagic,
               Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.workLocation = current;
        this.pranksterTurnsRemaining = 0;
    }

    /**
     * Crée un lutin avec la magie de Noël de départ par défaut.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public Elf(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri du lutin, différent quand il est farceur */
    @Override
    public String getSound() {
        return isPrankster() ? PRANKSTER_SOUND : SPECIES_SOUND;
    }

    /** @return le bâtiment où le lutin travaille */
    @Override
    public Building getWorkLocation() {
        return workLocation;
    }

    /** @param workLocation nouveau bâtiment de travail */
    @Override
    public void setWorkLocation(Building workLocation) {
        this.workLocation = workLocation;
    }

    /** @return vrai si le lutin est actuellement farceur */
    public boolean isPrankster() {
        return pranksterTurnsRemaining > 0;
    }

    /** @return le nombre de tours restants avant qu'il redevienne normal */
    public int getPranksterTurnsRemaining() {
        return pranksterTurnsRemaining;
    }

    /** Transforme le lutin en farceur pour la durée par défaut. */
    public void transformIntoPrankster() {
        transformIntoPrankster(DEFAULT_PRANKSTER_DURATION);
    }

    /**
     * Transforme le lutin en farceur pour un nombre de tours donné.
     *
     * @param turns nombre de tours de farces
     * @throws IllegalArgumentException si la durée n'est pas positive
     */
    public void transformIntoPrankster(int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException("La durée de transformation en lutin farceur doit être positive");
        }
        this.pranksterTurnsRemaining = turns;
        logEvent(EventType.INFO,
                getName() + " se transforme en lutin farceur pour " + turns + " tour(s) !");
    }

    /** Fait avancer d'un tour la transformation : le lutin redevient normal à la fin. */
    public void onTurnElapsed() {
        if (pranksterTurnsRemaining > 0) {
            pranksterTurnsRemaining--;
            if (pranksterTurnsRemaining == 0) {
                logEvent(EventType.INFO, getName() + " redevient un lutin normal.");
            }
        }
    }

    // Fait une farce (en quantité illimitée) affectant les autres occupants éveillés du même bâtiment
    /**
     * Le lutin farceur fait une farce aux occupants éveillés de son bâtiment : bonus de magie pour les humanoïdes qui ne travaillent pas, malus pour les créatures.
     *
     * @param prank la farce à jouer
     * @return vrai si la farce a eu lieu
     */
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
