package fr.timeoms.santa;

/**
 * Résultat d'une action du Père Noël, affiché tel quel dans les notifications JavaFX.
 *
 * @param success vrai si l'action a été effectuée
 * @param message explication lisible par le joueur
 */
public record ActionResult(boolean success, String message) {

    /**
     * Résultat d'une action réussie.
     *
     * @param message explication affichée au joueur
     * @return un résultat positif
     */
    public static ActionResult success(String message) {
        return new ActionResult(true, message);
    }

    /**
     * Résultat d'une action refusée ou ratée.
     *
     * @param message raison affichée au joueur
     * @return un résultat négatif
     */
    public static ActionResult failure(String message) {
        return new ActionResult(false, message);
    }
}
