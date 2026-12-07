package fr.timeoms.foods;

import java.util.Arrays;
import java.util.List;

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

    public String getDisplayName() {
        return displayName;
    }

    public int getNutritionalValue() {
        return nutritionalValue;
    }

    public int getValue() {
        return nutritionalValue;
    }

    public FoodCategory getCategory() {
        return category;
    }

    public boolean isTreat() {
        return category == FoodCategory.TREAT;
    }

    public static List<Food> getByCategory(FoodCategory category) {
        if (category == null) {
            return List.of();
        }
        return Arrays.stream(values())
                .filter(food -> food.category == category)
                .toList();
    }

    public static List<Food> getTreats() {
        return getByCategory(FoodCategory.TREAT);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
