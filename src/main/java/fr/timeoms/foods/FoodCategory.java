package fr.timeoms.foods;

public enum FoodCategory {
    STANDARD("Nourriture"),
    TREAT("Friandise");

    private final String displayName;

    FoodCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
