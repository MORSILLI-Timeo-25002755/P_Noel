package fr.timeoms.foods;

import java.util.Arrays;
import java.util.List;

/** Aliment du village, avec sa valeur nutritive et sa catégorie. */
public enum Food {
    CANDY("Bonbon", 8, FoodCategory.TREAT),
    BARLEY_SUGAR("Sucre d'orge", 12, FoodCategory.TREAT),
    MARSHMALLOW("Guimauve", 15, FoodCategory.STANDARD),
    BISCUIT("Biscuit", 20, FoodCategory.STANDARD),
    HOT_CHOCOLATE("Chocolat chaud", 25, FoodCategory.STANDARD),
    OATMEAL("Gruau d'avoine", 35, FoodCategory.STANDARD);

    private final String displayName;
    private final int nutritionalValue;
    private final FoodCategory category;

    Food(String displayName, int nutritionalValue, FoodCategory category) {
        this.displayName = displayName;
        this.nutritionalValue = nutritionalValue;
        this.category = category;
    }

    /** @return le nom affiché dans l'interface */
    public String getDisplayName() {
        return displayName;
    }

    /** @return la valeur nutritive de l'aliment */
    public int getNutritionalValue() {
        return nutritionalValue;
    }

    /** @return la valeur nutritive (même chose que {@link #getNutritionalValue()}) */
    public int getValue() {
        return nutritionalValue;
    }

    /** @return la catégorie de l'aliment */
    public FoodCategory getCategory() {
        return category;
    }

    /** @return {@code true} si c'est une friandise */
    public boolean isTreat() {
        return category == FoodCategory.TREAT;
    }

    /**
     * @param category catégorie recherchée
     * @return les aliments de cette catégorie, liste vide si {@code null}
     */
    public static List<Food> getByCategory(FoodCategory category) {
        if (category == null) {
            return List.of();
        }
        return Arrays.stream(values())
                .filter(food -> food.category == category)
                .toList();
    }

    /** @return toutes les friandises */
    public static List<Food> getTreats() {
        return getByCategory(FoodCategory.TREAT);
    }

    /** @return le nom affiché de l'aliment */
    @Override
    public String toString() {
        return displayName;
    }
}
