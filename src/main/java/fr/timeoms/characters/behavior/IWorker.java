package fr.timeoms.characters.behavior;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.buildings.Building;

public interface IWorker {

    // Import
    String getName();
    SimulationEventBus getSimulationEventBus();

    // Méthode abstraite d'Interface
    abstract Building getWorkLocation();
    abstract void setWorkLocation(Building workLocation);

    // Méthode par défaut
    default void work() {
        getSimulationEventBus().log(EventType.INFO, getName() + " part au travail");
    }
}
