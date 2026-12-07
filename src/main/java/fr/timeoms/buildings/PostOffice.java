package fr.timeoms.buildings;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.capabilities.Workable;

public class PostOffice extends Building implements IMaintenable {

    public PostOffice(String name, int area, int capacity, DegreeCleanliness indicator) {
        // bureau de poste ferme
        super(name, area, capacity, indicator, false);
    }

    public PostOffice(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage present peut travailler au bureau de poste (elfes postiers)
    public boolean canWorkHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer par (c instanceof PostalElf) quand l'issue #6 sera faite
        return c instanceof Workable;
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
            return "Bureau de poste interdit aux créatures";
        }
        return null;
    }
}
