package fr.timeoms.santa;

/**
 * Résultat d'une action du Père Noël, affiché tel quel dans les notifications JavaFX.
 *
 * @param success vrai si l'action a été effectuée
 * @param message explication lisible par le joueur
 */
public record ActionResult(boolean success, String message) {

    public static ActionResult success(String message) {
        return new ActionResult(true, message);
    }

    public static ActionResult failure(String message) {
        return new ActionResult(false, message);
    }
}
