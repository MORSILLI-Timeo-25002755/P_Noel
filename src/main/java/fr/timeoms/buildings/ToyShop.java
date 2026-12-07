package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;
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
    public boolean canEntertainHere(ICharacter c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer IEntertainable par Entertainable quand l'issue #5 sera faite
        return c instanceof IEntertainable;
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(ICharacter c) {
        // TODO a decommenter quand Creature (#4) et Lycanthrope (#7 / #26) seront implementes
        // if (c instanceof Creature) {
        //     if (c instanceof Lycanthrope lycan && lycan.canAccessHumanoidBuildings()) {
        //         return null;
        //     }
        //     return "Boutique de jouets interdite aux créatures";
        // }
        return null;
    }
}
