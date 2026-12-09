package fr.timeoms.characters;

/** Genre d'un personnage. */
public enum Gender {
    MALE("Masculin"),
    FEMALE("Féminin");

    private final String displayName;

    Gender(String displayName) {
        this.displayName = displayName;
    }

    /** @return le libellé français du genre */
    public String getDisplayName() {
        return displayName;
    }

    /** @return le libellé français du genre */
    @Override
    public String toString() {
        return displayName;
    }
}
