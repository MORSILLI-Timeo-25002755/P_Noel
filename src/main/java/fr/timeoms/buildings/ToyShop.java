package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.creatures.Lycanthrope;

/** Boutique de jouets : les personnages qui peuvent se divertir y gagnent de la magie. */
public class ToyShop extends Building implements IMaintenable {

    /**
     * Crée une boutique de jouets fermée.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public ToyShop(String name, int area, int capacity, DegreeCleanliness indicator) {
        // boutique de jouets fermee
        super(name, area, capacity, indicator, false);
    }

    /**
     * Crée une boutique de jouets propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     */
    public ToyShop(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage present peut s'y divertir
    /**
     * @param c personnage à tester
     * @return {@code true} si le personnage est présent et peut se divertir
     */
    public boolean canEntertainHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof Entertainable;
    }

    /** La boutique divertit déjà ses occupants. */
    @Override
    protected boolean alreadyEntertainsOccupants() {
        return true;
    }

    /** Les occupants se divertissent, sauf si la boutique est trop sale. */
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

    /** Un bâtiment de ce type reste toujours fermé. */
    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    /** Refuse les créatures, sauf les loups-garous qui peuvent entrer dans les bâtiments des humanoïdes. */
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
