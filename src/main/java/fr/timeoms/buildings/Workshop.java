package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;
import fr.timeoms.characters.behavior.IWorker;

public class Workshop extends Building implements IMaintenable {

    public Workshop(String name, int area, int capacity, DegreeCleanliness indicator) {
        // atelier de fabrication ferme
        super(name, area, capacity, indicator, false);
    }

    public Workshop(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage present fait partie des travailleurs de l'atelier (lutins et fees)
    public boolean canWorkHere(ICharacter c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer par (c instanceof Elf || c instanceof ChristmasFairy) quand l'issue #6 sera faite
        return c instanceof IWorker;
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
        //     return "Atelier interdit aux créatures";
        // }
        return null;
    }
}
