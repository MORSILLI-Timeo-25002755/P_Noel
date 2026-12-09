package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.humanoids.ChristmasFairy;
import fr.timeoms.characters.humanoids.Elf;

/** Atelier de fabrication : les lutins et les fées de Noël y travaillent. */
public class Workshop extends Building implements IMaintenable {

    /**
     * Crée un atelier fermé.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public Workshop(String name, int area, int capacity, DegreeCleanliness indicator) {
        // atelier de fabrication ferme
        super(name, area, capacity, indicator, false);
    }

    /**
     * Crée un atelier propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     */
    public Workshop(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // verifie si le personnage present fait partie des travailleurs de l'atelier (lutins et fees)
    /**
     * @param c personnage à tester
     * @return {@code true} si le personnage est présent et est un lutin ou une fée
     */
    public boolean canWorkHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof Elf || c instanceof ChristmasFairy;
    }

    /** Les lutins et les fées travaillent, sauf si l'atelier est trop sale. */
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
            return "Atelier interdit aux créatures";
        }
        return null;
    }
}
