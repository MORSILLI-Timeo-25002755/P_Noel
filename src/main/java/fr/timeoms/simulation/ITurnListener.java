package fr.timeoms.simulation;

// observer : les vues JavaFX se rafraichissent a la fin de chaque tour
public interface ITurnListener {
    void onTurnEnded(SimulationEngine engine);
}
