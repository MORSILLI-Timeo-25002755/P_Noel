package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.humanoids.ChristmasFairy;
import fr.timeoms.characters.humanoids.Elf;

public class Workshop extends Building implements IMaintenable {

    public Workshop(String name, int area, int capacity, DegreeCleanliness indicator) {
        // atelier de fabrication ferme
        super(name, area, capacity, indicator, false);
    }

    public Workshop(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage present fait partie des travailleurs de l'atelier (lutins et fees)
    public boolean canWorkHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof Elf || c instanceof ChristmasFairy;
    }

    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        if (isTooDirtyForActivity()) return;
        for (Character c : occupantsSnapshot()) {
            if (canWorkHere(c) && canCharacterPerformActivity(c)) {
                wakeUp(c);
                if (((Workable) c).work()) {
                    applyCleanlinessPenalty(c, Workable.WORK_MAGIC_GAIN);
                }
            }
        }
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(Character c) {
        if (c instanceof Creature) {
            if (c instanceof Lycanthrope lycan && lycan.canAccessHumanoidBuildings()) {
                return null;
            }
            return "Atelier interdit aux créatures";
        }
        return null;
    }
}
