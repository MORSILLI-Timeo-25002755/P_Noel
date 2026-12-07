package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;
import fr.timeoms.characters.behavior.IAuraFarmer;

public class MagicSchool extends Building implements IMaintenable {

    public MagicSchool(String name, int area, int capacity, DegreeCleanliness indicator) {
        // ecole de magie fermee, accessible aux humanoides comme aux creatures
        super(name, area, capacity, indicator, false);
    }

    public MagicSchool(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage peut s'y comporter librement en etre fantastique
    public boolean canBehaveAsFantasticBeingHere(ICharacter c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer IAuraFarmer par FantasticBeing quand l'issue #5 sera faite
        return c instanceof IAuraFarmer;
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }
}
