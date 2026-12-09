package fr.timeoms.buildings;

import java.util.Collection;
import java.util.Optional;

import fr.timeoms.characters.Character;
import fr.timeoms.foods.Food;

/** Confiserie : les personnages affamés y mangent la nourriture des réserves. */
public class Confectionery extends Building implements IMaintenable {

    /**
     * Crée une confiserie fermée.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public Confectionery(String name, int area, int capacity, DegreeCleanliness indicator) {
        // confiserie fermee, accueille tous les personnages
        super(name, area, capacity, indicator, false);
    }

    /**
     * Crée une confiserie propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     */
    public Confectionery(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // restaure un personnage present en piochant dans une reserve
    /**
     * Fait manger un personnage présent avec un aliment de la réserve.
     *
     * @param character personnage à nourrir
     * @param storage réserve où prendre l'aliment
     * @return {@code true} si le personnage a mangé
     */
    public boolean feedCharacter(Character character, Storage storage) {
        if (character == null || storage == null || !getCharacters().contains(character)) {
            return false;
        }
        Optional<Food> food = storage.takeAnyAvailableFood();
        if (food.isEmpty()) {
            return false;
        }
        // un personnage doit etre actif pour pouvoir manger
        if (character.isResting()) {
            character.activate();
        }
        return character.eat(food.get());
    }

    // restaure tous les occupants via les reserves disponibles du village
    /**
     * Nourrit les occupants qui ont faim avec les réserves du village.
     *
     * @param storages réserves disponibles
     * @return le nombre de personnages nourris
     */
    public int feedOccupants(Collection<Storage> storages) {
        if (storages == null || storages.isEmpty() || isTooDirtyForActivity()) return 0;
        int fedCount = 0;
        for (Character c : occupantsSnapshot()) {
            if (c.getHungriness() <= 0) {
                continue;
            }
            for (Storage storage : storages) {
                if (storage != null && !storage.isEmpty() && feedCharacter(c, storage)) {
                    fedCount++;
                    break;
                }
            }
        }
        return fedCount;
    }

    /** Nourrit les occupants. */
    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        feedOccupants(storages);
    }

    /** Un bâtiment de ce type reste toujours fermé. */
    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }
}
