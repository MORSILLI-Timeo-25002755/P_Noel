package fr.timeoms.characters.creatures;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.events.SimulationEventBus;

/** Esprit du Nord : une créature fantastique. */
public class NorthernSpirit extends Creature implements FantasticBeing {
    /** Magie de Noël par défaut à la création. */
    public static final int DEFAULT_INITIAL_MAGIC = 150;
    /** Cri de l'esprit du Nord. */
    public static final String SPECIES_SOUND = "Ouuuuh... *souffle boréal glacé*";

    /**
     * Crée un esprit du Nord ; les paramètres sont ceux de {@link Character}.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public NorthernSpirit(String name, Gender gender, int age, int christmasMagic,
                          Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }

    /**
     * Crée un esprit du Nord avec la magie de Noël par défaut.
     *
     * @param name nom du personnage
     * @param gender genre du personnage
     * @param age âge en années
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public NorthernSpirit(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri de l'esprit du Nord */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }
}
