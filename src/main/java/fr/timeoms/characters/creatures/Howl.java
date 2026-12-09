package fr.timeoms.characters.creatures;

import java.util.Objects;

public record Howl(Lycanthrope sender, HowlType type, Lycanthrope target, boolean response) {

    public Howl {
        Objects.requireNonNull(sender, "Un hurlement a toujours un émetteur");
        Objects.requireNonNull(type, "Le type de hurlement est obligatoire");
    }

    public Howl(Lycanthrope sender, HowlType type) {
        this(sender, type, null, false);
    }

    public String describe() {
        String status = sender.isSolitary() ? "solitaire" : "rang " + sender.getRank();
        return sender.getName() + " (" + sender.getGender() + ", " + status + ", niveau " + sender.getLevel()
                + ") : hurlement de " + type.getDisplayName() + " « " + type.getSound() + " »"
                + (target == null ? "" : " envers " + target.getName())
                + (response ? " [réponse]" : "");
    }
}
