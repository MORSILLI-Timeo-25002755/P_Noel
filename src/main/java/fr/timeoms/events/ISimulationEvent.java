package fr.timeoms.events;

/** Écouteur d'événements de la simulation. */
public interface ISimulationEvent {
    /**
     * Appelé à chaque événement publié.
     *
     * @param event événement reçu
     */
    void accept(SimulationEvent event);
}
