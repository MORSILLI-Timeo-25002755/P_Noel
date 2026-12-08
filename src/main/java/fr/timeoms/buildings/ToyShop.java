package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.creatures.Lycanthrope;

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
        return c instanceof Entertainable;
    }

    @Override
    protected boolean alreadyEntertainsOccupants() {
        return true;
    }

    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        if (isTooDirtyForActivity()) return;
        for (Character c : occupantsSnapshot()) {
            if (canEntertainHere(c) && canCharacterPerformActivity(c)) {
                wakeUp(c);
                if (((Entertainable) c).entertain()) {
                    applyCleanlinessPenalty(c, Entertainable.ENTERTAIN_MAGIC_GAIN);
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
            return "Boutique de jouets interdite aux créatures";
        }
        return null;
    }
}
