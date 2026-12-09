package fr.timeoms.buildings;

/** État de propreté d'un bâtiment : mauvais, correct ou bon. */
public enum DegreeCleanliness {
    /** Trop sale : plus aucune activité et perte de magie pour les occupants. */
    BAD(2, "Mauvais"),
    /** Un peu sale : activités à moitié efficaces. */
    OK(1, "Correct"),
    /** Propre. */
    GOOD(0, "Bon");

    private final int id;
    private final String displayName;

    DegreeCleanliness(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    /** @return le nom affiché dans l'interface */
    public String getDisplayName() {
        return displayName;
    }

    /** @return l'état un cran plus sale (mauvais reste mauvais) */
    public DegreeCleanliness degrade() {
        return switch (this) {
            case GOOD -> OK;
            case OK, BAD -> BAD;
        };
    }

    /** @return l'état propre (bon) */
    public DegreeCleanliness clean() {
        return GOOD;
    }
}
