package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Humanoid;

/** Chalet dortoir : réservé aux humanoïdes, un seul genre à la fois, on y récupère de la fatigue. */
public class DormitoryChalet extends Building implements IMaintenable {

    /**
     * Crée un chalet dortoir.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public DormitoryChalet(String name, int area, int capacity, DegreeCleanliness indicator) {
        // chalet dortoir toujours ferme
        super(name, area, capacity, indicator, false);
    }

    /**
     * Crée un chalet dortoir propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     */
    public DormitoryChalet(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // permet aux humanoides presents de se reposer (rest() reduit aussi la fatigue)
    /** Fait se reposer tous les occupants. */
    public void restOccupants() {
        for (Character c : occupantsSnapshot()) {
            c.rest();
        }
    }

    // on peut dormir meme dans un dortoir sale, seules les activites sont penalisees
    /** Fait dormir les occupants. */
    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        restOccupants();
    }

    /** Un bâtiment de ce type reste toujours fermé. */
    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    /** Refuse les non-humanoïdes et les personnages de genre différent des occupants. */
    @Override
    protected String getRestrictionReason(Character c) {
        if (!(c instanceof Humanoid)) {
            return "Chalet dortoir réservé aux humanoïdes";
        }
        if (!getCharacters().isEmpty()) {
            Character first = getCharacters().iterator().next();
            if (first.getGender() != c.getGender()) {
                return "Chalet dortoir non mixte (genre différent des occupants actuels)";
            }
        }
        return null;
    }
}
