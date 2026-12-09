package fr.timeoms.simulation;

/**
 * Photo de l'état global du village pour la barre de statut : calculée dans le modèle,
 * donc testable sans JavaFX, le contrôleur ne fait que l'afficher.
 */
public record VillageStatus(
        int turn,
        String clock,
        boolean matingSeason,
        int totalMagic,
        int defeatThreshold,
        int victoryThreshold,
        int characters,
        int maxCapacity,
        int usedArea,
        int maxArea,
        int remainingActions,
        int maxActions
) {

    // position de la jauge : 0 au seuil de defaite, 1 au seuil de victoire
    public double magicProgress() {
        double range = (double) victoryThreshold - defeatThreshold;
        if (range <= 0) {
            return 0;
        }
        return Math.clamp((totalMagic - defeatThreshold) / range, 0.0, 1.0);
    }

    public boolean isMagicCritical() {
        return magicProgress() < 0.25;
    }
}
