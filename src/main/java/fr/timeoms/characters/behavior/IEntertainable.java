package fr.timeoms.characters.behavior;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public interface IEntertainable {

    // Import
    String getName();
    SimulationEventBus getSimulationEventBus();
    void addChristmasMagic(int value);

    // Méthode par défaut
    default void enternain() {
        getSimulationEventBus().log(EventType.INFO, getName() + " se divertit.");
        addChristmasMagic(5);
    }
}
