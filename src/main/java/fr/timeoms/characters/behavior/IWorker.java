package fr.timeoms.characters.behavior;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.buildings.Building;

public interface IWorker {

    String getName();
    SimulationEventBus getSimulationEventBus();

    Building getWorkLocation();
    void setWorkLocation(Building workLocation);

    default void work() {
        if (getSimulationEventBus() != null) {
            getSimulationEventBus().log(EventType.INFO, getName() + " part au travail.");
        }
    }
}
