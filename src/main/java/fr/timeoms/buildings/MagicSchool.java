package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.capabilities.FantasticBeing;

/** École de magie : les êtres fantastiques y pratiquent leur magie. */
public class MagicSchool extends Building implements IMaintenable {

    /**
     * Crée une école de magie fermée.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public MagicSchool(String name, int area, int capacity, DegreeCleanliness indicator) {
        // ecole de magie fermee, accessible aux humanoides comme aux creatures
        super(name, area, capacity, indicator, false);
    }

    /**
     * Crée une école de magie propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     */
    public MagicSchool(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage peut s'y comporter librement en etre fantastique
    /**
     * @param c personnage à tester
     * @return {@code true} si le personnage est présent et est un être fantastique
     */
    public boolean canBehaveAsFantasticBeingHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof FantasticBeing;
    }

    /** Les êtres fantastiques valides pratiquent leur magie, sauf si l'école est trop sale. */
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

    /** Un bâtiment de ce type reste toujours fermé. */
    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }
}
