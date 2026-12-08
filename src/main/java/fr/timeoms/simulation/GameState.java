package fr.timeoms.simulation;

/**
 * État de la partie, vérifié à la fin de chaque tour.
 */
public enum GameState {
    RUNNING("Partie en cours"),
    VICTORY_SANTA_TOUR("Victoire : la tournée du Père Noël est lancée !"),
    DEFEAT_LOW_MAGIC("Défaite : la magie de Noël s'est éteinte...");

    private final String displayName;

    GameState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isOver() {
        return this != RUNNING;
    }
}
