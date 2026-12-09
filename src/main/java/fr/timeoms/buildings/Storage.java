package fr.timeoms.buildings;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import fr.timeoms.characters.Character;
import fr.timeoms.foods.Food;

// pas de IMaintenable car les reserves n'ont pas besoin d'entretien
/** Réserve de nourriture : stocke chaque aliment jusqu'à une quantité maximale. N'accueille aucun personnage. */
public class Storage extends Building {
    private static final int DEFAULT_AREA = 40;
    private static final int DEFAULT_MAX_PER_FOOD = 50;

    private final EnumMap<Food, Integer> stocks = new EnumMap<>(Food.class);
    private final int maxQuantityPerFood;

    /**
     * Crée une réserve vide.
     *
     * @param name nom de la réserve
     * @param area superficie en m²
     * @param maxQuantityPerFood quantité maximale pour chaque aliment
     * @throws IllegalArgumentException si la quantité maximale n'est pas positive
     */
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

    /**
     * Crée une réserve vide avec la superficie et la quantité maximale par défaut.
     *
     * @param name nom de la réserve
     */
    public Storage(String name) {
        this(name, DEFAULT_AREA, DEFAULT_MAX_PER_FOOD);
    }

    // ajoute de la nourriture sans depasser la limite max, renvoie la quantite ajoutee
    /**
     * Ajoute de la nourriture sans dépasser la quantité maximale.
     *
     * @param food aliment à ajouter
     * @param quantity quantité demandée
     * @return la quantité réellement ajoutée
     */
    public int addFood(Food food, int quantity) {
        if (food == null || quantity <= 0) return 0;
        int current = stocks.getOrDefault(food, 0);
        int added = Math.min(quantity, maxQuantityPerFood - current);
        stocks.put(food, current + added);
        return added;
    }

    /**
     * Retire une unité d'un aliment.
     *
     * @param food aliment à retirer
     * @return {@code true} s'il y en avait en stock
     */
    public boolean consumeFood(Food food) {
        return consumeFood(food, 1);
    }

    /**
     * Retire une quantité d'un aliment.
     *
     * @param food aliment à retirer
     * @param quantity quantité à retirer
     * @return {@code true} si le stock était suffisant
     */
    public boolean consumeFood(Food food, int quantity) {
        if (food == null || quantity <= 0) return false;
        int current = stocks.getOrDefault(food, 0);
        if (current < quantity) return false;
        stocks.put(food, current - quantity);
        return true;
    }

    // prend le premier aliment dispo en stock
    /**
     * Prend une unité du premier aliment disponible.
     *
     * @return l'aliment pris, ou vide si la réserve est vide
     */
    public Optional<Food> takeAnyAvailableFood() {
        for (Food food : Food.values()) {
            if (consumeFood(food, 1)) {
                return Optional.of(food);
            }
        }
        return Optional.empty();
    }

    /**
     * @param food aliment demandé
     * @return la quantité en stock
     */
    public int getQuantity(Food food) {
        if (food == null) return 0;
        return stocks.getOrDefault(food, 0);
    }

    /** @return les stocks par aliment (lecture seule) */
    public Map<Food, Integer> getStocks() {
        return Collections.unmodifiableMap(stocks);
    }

    /** @return la quantité maximale par aliment */
    public int getMaxQuantityPerFood() {
        return maxQuantityPerFood;
    }

    /** @return le nombre total d'unités de nourriture */
    public int getTotalFoodCount() {
        int sum = 0;
        for (int qty : stocks.values()) {
            sum += qty;
        }
        return sum;
    }

    /** @return {@code true} s'il n'y a plus aucune nourriture */
    public boolean isEmpty() {
        return getTotalFoodCount() == 0;
    }

    /**
     * @param food aliment demandé
     * @return {@code true} si cet aliment a atteint la quantité maximale
     */
    public boolean isFull(Food food) {
        return food != null && getQuantity(food) >= maxQuantityPerFood;
    }

    /** Une réserve reste toujours propre. */
    @Override
    public void setIndicator(DegreeCleanliness indicator) {
        // une reserve ne se salit jamais
        super.setIndicator(DegreeCleanliness.GOOD);
    }

    /** Un bâtiment de ce type reste toujours fermé. */
    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    /** Une réserve n'accueille aucun personnage. */
    @Override
    protected String getRestrictionReason(Character c) {
        return "Une réserve n'accueille aucun personnage";
    }
}
