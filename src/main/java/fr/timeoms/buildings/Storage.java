package fr.timeoms.buildings;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import fr.timeoms.characters.ICharacter;
import fr.timeoms.foods.Food;

// pas de IMaintenable car les reserves n'ont pas besoin d'entretien
public class Storage extends Building {
    private static final int DEFAULT_AREA = 40;
    private static final int DEFAULT_MAX_PER_FOOD = 50;

    private final EnumMap<Food, Integer> stocks = new EnumMap<>(Food.class);
    private final int maxQuantityPerFood;

    public Storage(String name, int area, int maxQuantityPerFood) {
        super(name, area, 0, DegreeCleanliness.GOOD, false);
        if (maxQuantityPerFood <= 0) {
            throw new IllegalArgumentException("La capacité de stockage doit être positive");
        }
        this.maxQuantityPerFood = maxQuantityPerFood;
        for (Food food : Food.values()) {
            stocks.put(food, 0);
        }
    }

    public Storage(String name) {
        this(name, DEFAULT_AREA, DEFAULT_MAX_PER_FOOD);
    }

    // ajoute de la nourriture sans depasser la limite max, renvoie la quantite ajoutee
    public int addFood(Food food, int quantity) {
        if (food == null || quantity <= 0) return 0;
        int current = stocks.getOrDefault(food, 0);
        int added = Math.min(quantity, maxQuantityPerFood - current);
        stocks.put(food, current + added);
        return added;
    }

    public boolean consumeFood(Food food) {
        return consumeFood(food, 1);
    }

    public boolean consumeFood(Food food, int quantity) {
        if (food == null || quantity <= 0) return false;
        int current = stocks.getOrDefault(food, 0);
        if (current < quantity) return false;
        stocks.put(food, current - quantity);
        return true;
    }

    // prend le premier aliment dispo en stock
    public Optional<Food> takeAnyAvailableFood() {
        for (Food food : Food.values()) {
            if (consumeFood(food, 1)) {
                return Optional.of(food);
            }
        }
        return Optional.empty();
    }

    public int getQuantity(Food food) {
        if (food == null) return 0;
        return stocks.getOrDefault(food, 0);
    }

    public Map<Food, Integer> getStocks() {
        return Collections.unmodifiableMap(stocks);
    }

    public int getMaxQuantityPerFood() {
        return maxQuantityPerFood;
    }

    public int getTotalFoodCount() {
        int sum = 0;
        for (int qty : stocks.values()) {
            sum += qty;
        }
        return sum;
    }

    public boolean isEmpty() {
        return getTotalFoodCount() == 0;
    }

    public boolean isFull(Food food) {
        return food != null && getQuantity(food) >= maxQuantityPerFood;
    }

    @Override
    public void setIndicator(DegreeCleanliness indicator) {
        // une reserve ne se salit jamais
        super.setIndicator(DegreeCleanliness.GOOD);
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(ICharacter c) {
        return "Une réserve n'accueille aucun personnage";
    }
}
