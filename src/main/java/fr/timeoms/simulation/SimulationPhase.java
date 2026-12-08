package fr.timeoms.simulation;

/**
 * Phase du tour : SIMULATION (le moteur déroule les événements), PLAYER_TURN (le joueur dirige
 * le Père Noël), GAME_OVER (plus aucun tour possible).
 */
public enum SimulationPhase {
    SIMULATION,
    PLAYER_TURN,
    GAME_OVER
}
