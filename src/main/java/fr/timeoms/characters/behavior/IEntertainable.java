package fr.timeoms.characters.behavior;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public interface IEntertainable {
    int ENTERTAIN_MAGIC_GAIN = 5;

    String getName();
    SimulationEventBus getSimulationEventBus();
    void addChristmasMagic(int value);

    default void entertain() {
        if (getSimulationEventBus() != null) {
            getSimulationEventBus().log(EventType.INFO, getName() + " se divertit.");
        }
        addChristmasMagic(ENTERTAIN_MAGIC_GAIN);
    }
}
