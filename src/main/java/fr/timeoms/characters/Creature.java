package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.SimulationEventBus;

/** Personnage non humain : lycanthrope, renne, esprit du Nord, bonhomme de neige... */
public abstract non-sealed class Creature extends Character {

    /**
     * Crée une créature ; les paramètres sont ceux de {@link Character}.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    protected Creature(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }
}
