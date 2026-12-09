package fr.timeoms.simulation;

/**
 * Observer : les vues JavaFX se rafraîchissent à la fin de chaque tour.
 */
public interface ITurnListener {
    /**
     * Appelée quand un tour est terminé.
     *
     * @param engine le moteur de simulation
     */
    void onTurnEnded(SimulationEngine engine);
}
