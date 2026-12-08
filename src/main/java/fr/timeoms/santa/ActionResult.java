package fr.timeoms.santa;

// resultat d'une action du Pere Noel, affiche tel quel dans les notifications JavaFX
public record ActionResult(boolean success, String message) {

    public static ActionResult success(String message) {
        return new ActionResult(true, message);
    }

    public static ActionResult failure(String message) {
        return new ActionResult(false, message);
    }
}
