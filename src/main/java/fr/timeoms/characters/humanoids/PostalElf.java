package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.SimulationEventBus;

/** Elfe postier : il travaille au courrier du Père Noël. */
public class PostalElf extends Humanoid implements Workable {
    /** Magie de Noël de départ d'un elfe postier. */
    public static final int DEFAULT_INITIAL_MAGIC = 80;
    /** Cri de l'elfe postier. */
    public static final String SPECIES_SOUND = "Courrier pour le Père Noël !";

    private Building workLocation;

    /**
     * Crée un elfe postier avec une magie de Noël de départ choisie.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public PostalElf(String name, Gender gender, int age, int christmasMagic,
                     Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.workLocation = current;
    }

    /**
     * Crée un elfe postier avec la magie de Noël de départ par défaut.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public PostalElf(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri de l'elfe postier */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    /** @return le bâtiment où l'elfe travaille */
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
