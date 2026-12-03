package fr.timeoms.events;

public interface ISimulationEvent {
    void accept(SimulationEvent event);
}
