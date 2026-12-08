package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.humanoids.PostalElf;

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
        return c instanceof PostalElf;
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
            return "Bureau de poste interdit aux créatures";
        }
        return null;
    }
}
