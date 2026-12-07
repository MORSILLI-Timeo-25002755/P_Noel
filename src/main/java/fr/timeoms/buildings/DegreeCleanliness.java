package fr.timeoms.buildings;

public enum DegreeCleanliness {
    BAD(2),
    OK(1),
    GOOD(0);

    private final int id;

    DegreeCleanliness(int id) {
        this.id = id;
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
