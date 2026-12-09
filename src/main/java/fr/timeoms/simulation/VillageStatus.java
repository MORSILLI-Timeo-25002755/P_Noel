package fr.timeoms.simulation;

/**
 * Photo de l'état global du village pour la barre de statut : calculée dans le modèle,
 * donc testable sans JavaFX, le contrôleur ne fait que l'afficher.
 *
 * @param turn             numéro du tour
 * @param clock            heure du village formatée
 * @param matingSeason     {@code true} pendant la saison des amours
 * @param totalMagic       magie de Noël totale
 * @param defeatThreshold  seuil de défaite
 * @param victoryThreshold seuil de la tournée
 * @param characters       nombre de personnages
 * @param maxCapacity      capacité d'accueil du village
 * @param usedArea         superficie occupée en m²
 * @param maxArea          superficie maximale en m²
 * @param remainingActions actions du Père Noël restantes ce tour
 * @param maxActions       actions du Père Noël par tour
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
    /** @return la position de la magie entre le seuil de défaite (0) et le seuil de victoire (1) */
    public double magicProgress() {
        double range = (double) victoryThreshold - defeatThreshold;
        if (range <= 0) {
            return 0;
        }
        return Math.clamp((totalMagic - defeatThreshold) / range, 0.0, 1.0);
    }

    /** @return vrai si la magie est dans le quart bas de la jauge */
    public boolean isMagicCritical() {
        return magicProgress() < 0.25;
    }
}
