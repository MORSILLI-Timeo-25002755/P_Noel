package fr.timeoms.characters.behavior;

import fr.timeoms.Events.EventType;
import fr.timeoms.Events.SimulationEventBus;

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
