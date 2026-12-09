package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.SimulationEventBus;

/** Personnage humain (ou assimilé) qui peut travailler. */
public abstract non-sealed class Humanoid extends Character {
    private boolean working;

    /**
     * Crée un humanoïde qui ne travaille pas encore ; les paramètres sont ceux de {@link Character}.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    protected Humanoid(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.working = false;
    }

    /** @return {@code true} si l'humanoïde est en train de travailler */
    public boolean isWorking() {
        return working;
    }

    /** @param working {@code true} si l'humanoïde se met au travail */
    public void setWorking(boolean working) {
        this.working = working;
    }
}
