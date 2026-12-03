package fr.timeoms.Events;

public interface ISimulationEvent {
    void accept(SimulationEvent event);
}
