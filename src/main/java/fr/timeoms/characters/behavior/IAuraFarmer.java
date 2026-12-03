package fr.timeoms.characters.behavior;

import fr.timeoms.Events.EventType;
import fr.timeoms.Events.SimulationEventBus;

public interface IAuraFarmer {
    String getName();
    SimulationEventBus getSimulationEventBus();
    void addChristmasMagic(int value);

    default void aura_farming() {
        getSimulationEventBus().log(EventType.INFO, getName() + " dégage une aura légendaire.");
        addChristmasMagic(10);
    }
}
