package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.capabilities.FantasticBeing;

public class MagicSchool extends Building implements IMaintenable {

    public MagicSchool(String name, int area, int capacity, DegreeCleanliness indicator) {
        // ecole de magie fermee, accessible aux humanoides comme aux creatures
        super(name, area, capacity, indicator, false);
    }

    public MagicSchool(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage peut s'y comporter librement en etre fantastique
    public boolean canBehaveAsFantasticBeingHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof FantasticBeing;
    }

    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        if (isTooDirtyForActivity()) return;
        for (Character c : occupantsSnapshot()) {
            if (canBehaveAsFantasticBeingHere(c) && canCharacterPerformActivity(c)) {
                wakeUp(c);
                if (((FantasticBeing) c).behaveAsFantasticBeing()) {
                    applyCleanlinessPenalty(c, FantasticBeing.FANTASTIC_MAGIC_GAIN);
                }
            }
        }
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }
}
