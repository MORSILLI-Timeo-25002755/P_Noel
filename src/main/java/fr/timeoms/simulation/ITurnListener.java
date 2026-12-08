package fr.timeoms.simulation;

/**
 * Observer : les vues JavaFX se rafraîchissent à la fin de chaque tour.
 */
public interface ITurnListener {
    void onTurnEnded(SimulationEngine engine);
}
