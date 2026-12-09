package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.SimulationEventBus;

/** Fée de Noël : elle travaille et fait partie des êtres fantastiques. */
public class ChristmasFairy extends Humanoid implements Workable, FantasticBeing {
    /** Magie de Noël de départ d'une fée. */
    public static final int DEFAULT_INITIAL_MAGIC = 150;
    /** Cri de la fée. */
    public static final String SPECIES_SOUND = "Poussière d'étoiles et magie de Noël !";

    private Building workLocation;

    /**
     * Crée une fée avec une magie de Noël de départ choisie.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public ChristmasFairy(String name, Gender gender, int age, int christmasMagic,
                          Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.workLocation = current;
    }

    /**
     * Crée une fée avec la magie de Noël de départ par défaut.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public ChristmasFairy(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri de la fée */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    /** @return le bâtiment où la fée travaille */
    @Override
    public Building getWorkLocation() {
        return workLocation;
    }

    /** @param workLocation nouveau bâtiment de travail */
    @Override
    public void setWorkLocation(Building workLocation) {
        this.workLocation = workLocation;
    }
}
