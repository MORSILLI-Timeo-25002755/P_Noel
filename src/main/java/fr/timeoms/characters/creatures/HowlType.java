package fr.timeoms.characters.creatures;

/** Type de hurlement : appartenance, domination, soumission ou agression. */
public enum HowlType {
    PACK_AFFILIATION("appartenance", "Aouuuuh ! Ici, c'est chez nous !"),
    DOMINATION("domination", "Grrraouh !"),
    SUBMISSION("soumission", "Ouuuh..."),
    AGGRESSION("agressivité", "GRRRR !");

    private final String displayName;
    private final String sound;

    HowlType(String displayName, String sound) {
        this.displayName = displayName;
        this.sound = sound;
    }

    /** @return le libellé français du type de hurlement */
    public String getDisplayName() {
        return displayName;
    }

    /** @return le texte du hurlement */
    public String getSound() {
        return sound;
    }
}
