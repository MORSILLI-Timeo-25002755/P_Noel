package fr.timeoms.characters.behavior;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public interface IAuraFarmer {
    int AURA_FARMING_MAGIC_GAIN = 10;

    String getName();
    SimulationEventBus getSimulationEventBus();
    void addChristmasMagic(int value);

    default void auraFarming() {
        if (getSimulationEventBus() != null) {
            getSimulationEventBus().log(EventType.INFO, getName() + " dégage une aura légendaire.");
        }
        addChristmasMagic(AURA_FARMING_MAGIC_GAIN);
    }
}
