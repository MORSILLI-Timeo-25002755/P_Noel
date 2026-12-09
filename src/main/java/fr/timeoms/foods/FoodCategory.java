package fr.timeoms.foods;

/** Catégorie d'aliment : nourriture standard ou friandise. */
public enum FoodCategory {
    STANDARD("Nourriture"),
    TREAT("Friandise");

    private final String displayName;

    FoodCategory(String displayName) {
        this.displayName = displayName;
    }

    /** @return le nom affiché dans l'interface */
    public String getDisplayName() {
        return displayName;
    }

    /** @return le nom affiché de la catégorie */
    @Override
    public String toString() {
        return displayName;
    }
}
