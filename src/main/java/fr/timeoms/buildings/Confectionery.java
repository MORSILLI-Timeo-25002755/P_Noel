package fr.timeoms.buildings;

import java.util.Collection;
import java.util.Optional;

import fr.timeoms.characters.CharacterState;
import fr.timeoms.characters.ICharacter;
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
    public boolean feedCharacter(ICharacter character, Storage storage) {
        if (character == null || storage == null || !getCharacters().contains(character)) {
            return false;
        }
        Optional<Food> food = storage.takeAnyAvailableFood();
        if (food.isEmpty()) {
            return false;
        }
        // un personnage doit etre actif pour pouvoir manger
        // TODO remplacer par if (character.isResting()) character.activate(); quand #4 sera fait
        character.setState(CharacterState.ACTIVITY);
        character.eat(food.get());
        return true;
    }

    // restaure tous les occupants via les reserves disponibles du village
    public int feedOccupants(Collection<Storage> storages) {
        if (storages == null || storages.isEmpty()) return 0;
        int fedCount = 0;
        for (ICharacter c : getCharacters()) {
            // TODO quand getHungriness() (#4) sera fait, verifier c.getHungriness() > 0 avant de consommer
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
    public void setOpen(boolean open) {
        super.setOpen(false);
    }
}
