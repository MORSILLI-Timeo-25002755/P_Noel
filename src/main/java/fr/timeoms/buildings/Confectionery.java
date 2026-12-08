package fr.timeoms.buildings;

import java.util.Collection;
import java.util.Optional;

import fr.timeoms.characters.Character;
import fr.timeoms.foods.Food;

public class Confectionery extends Building implements IMaintenable {

    public Confectionery(String name, int area, int capacity, DegreeCleanliness indicator) {
        // confiserie fermee, accueille tous les personnages
        super(name, area, capacity, indicator, false);
    }

    public Confectionery(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // restaure un personnage present en piochant dans une reserve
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

    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        feedOccupants(storages);
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }
}
