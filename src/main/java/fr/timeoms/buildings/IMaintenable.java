package fr.timeoms.buildings;

import fr.timeoms.characters.Character;

import java.util.HashSet;

public interface IMaintenable {

    DegreeCleanliness getIndicator();
    HashSet<Character> getCharacters();
    void setIndicator(DegreeCleanliness indicator);

    default void maintain() {
        if(getIndicator().equals(DegreeCleanliness.BAD))  {
            if(getCharacters().isEmpty()) {
                setIndicator(getIndicator().next());
            }
        }
    }
}
