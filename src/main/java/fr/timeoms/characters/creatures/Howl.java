package fr.timeoms.characters.creatures;

import java.util.Objects;

/**
 * Hurlement émis par un lycanthrope, éventuellement dirigé vers un autre.
 *
 * @param sender l'émetteur
 * @param type le type de hurlement
 * @param target le lycanthrope visé, ou {@code null}
 * @param response {@code true} si c'est une réponse à un autre hurlement
 */
public record Howl(Lycanthrope sender, HowlType type, Lycanthrope target, boolean response) {

    /** @throws NullPointerException si l'émetteur ou le type est nul */
    public Howl {
        Objects.requireNonNull(sender, "Un hurlement a toujours un émetteur");
        Objects.requireNonNull(type, "Le type de hurlement est obligatoire");
    }

    /**
     * Crée un hurlement sans cible, qui n'est pas une réponse.
     *
     * @param sender l'émetteur
     * @param type le type de hurlement
     */
    public Howl(Lycanthrope sender, HowlType type) {
        this(sender, type, null, false);
    }

    /** @return une phrase qui décrit le hurlement, pour le journal */
    public String describe() {
        String status = sender.isSolitary() ? "solitaire" : "rang " + sender.getRank();
        return sender.getName() + " (" + sender.getGender() + ", " + status + ", niveau " + sender.getLevel()
                + ") : hurlement de " + type.getDisplayName() + " « " + type.getSound() + " »"
                + (target == null ? "" : " envers " + target.getName())
                + (response ? " [réponse]" : "");
    }
}
