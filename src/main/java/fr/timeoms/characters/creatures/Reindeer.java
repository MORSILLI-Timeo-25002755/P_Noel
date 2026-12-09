package fr.timeoms.characters.creatures;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.events.SimulationEventBus;

/** Renne du village. */
public class Reindeer extends Creature {
    /** Magie de Noël par défaut à la création. */
    public static final int DEFAULT_INITIAL_MAGIC = 80;
    /** Cri du renne. */
    public static final String SPECIES_SOUND = "Snort ! *tintement de clochettes*";

    /**
     * Crée un renne ; les paramètres sont ceux de {@link Character}.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public Reindeer(String name, Gender gender, int age, int christmasMagic,
                    Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }

    /**
     * Crée un renne avec la magie de Noël par défaut.
     *
     * @param name nom du personnage
     * @param gender genre du personnage
     * @param age âge en années
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public Reindeer(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri du renne */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }
}
