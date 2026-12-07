package fr.timeoms.buildings;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.behavior.IEntertainable;

public class ToyShop extends Building implements IMaintenable {

    public ToyShop(String name, int area, int capacity, DegreeCleanliness indicator) {
        // boutique de jouets fermee
        super(name, area, capacity, indicator, false);
    }

    public ToyShop(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage present peut s'y divertir
    public boolean canEntertainHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer IEntertainable par Entertainable quand l'issue #5 sera faite
        return c instanceof IEntertainable;
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(Character c) {
        if (c instanceof Creature) {
            // TODO a decommenter quand Lycanthrope (#7 / #26) sera implemente
            // if (c instanceof Lycanthrope lycan && lycan.canAccessHumanoidBuildings()) {
            //     return null;
            // }
            return "Boutique de jouets interdite aux créatures";
        }
        return null;
    }
}
