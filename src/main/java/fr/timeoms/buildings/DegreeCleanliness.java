package fr.timeoms.buildings;

public enum DegreeCleanliness {
    BAD(2, "Mauvais"),
    OK(1, "Correct"),
    GOOD(0, "Bon");

    private final int id;
    private final String displayName;

    DegreeCleanliness(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public DegreeCleanliness degrade() {
        return switch (this) {
            case GOOD -> OK;
            case OK, BAD -> BAD;
        };
    }

    public DegreeCleanliness clean() {
        return GOOD;
    }
}
