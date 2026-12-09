package fr.timeoms.characters.creatures;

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

    public String getDisplayName() {
        return displayName;
    }

    public String getSound() {
        return sound;
    }
}
