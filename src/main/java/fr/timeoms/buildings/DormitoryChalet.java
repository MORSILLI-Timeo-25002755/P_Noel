package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Humanoid;

public class DormitoryChalet extends Building implements IMaintenable {

    public DormitoryChalet(String name, int area, int capacity, DegreeCleanliness indicator) {
        // chalet dortoir toujours ferme
        super(name, area, capacity, indicator, false);
    }

    public DormitoryChalet(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // permet aux humanoides presents de se reposer (rest() reduit aussi la fatigue)
    public void restOccupants() {
        for (Character c : occupantsSnapshot()) {
            c.rest();
        }
    }

    // on peut dormir meme dans un dortoir sale, seules les activites sont penalisees
    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        restOccupants();
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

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
