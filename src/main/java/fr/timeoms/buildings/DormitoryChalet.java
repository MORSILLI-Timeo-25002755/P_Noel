package fr.timeoms.buildings;

import fr.timeoms.characters.CharacterState;
import fr.timeoms.characters.ICharacter;

public class DormitoryChalet extends Building implements IMaintenable {

    public DormitoryChalet(String name, int area, int capacity, DegreeCleanliness indicator) {
        // chalet dortoir toujours ferme
        super(name, area, capacity, indicator, false);
    }

    public DormitoryChalet(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // permet aux humanoides presents de se reposer
    public void restOccupants() {
        for (ICharacter c : getCharacters()) {
            // TODO remplacer par if (!c.isResting()) c.rest(); quand l'issue #4 sera faite
            c.setState(CharacterState.REST);
        }
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(ICharacter c) {
        // TODO a decommenter quand Humanoid et Gender (#4) seront implementes
        // if (!(c instanceof Humanoid)) {
        //     return "Chalet dortoir réservé aux humanoïdes";
        // }
        // if (!getCharacters().isEmpty()) {
        //     ICharacter first = getCharacters().iterator().next();
        //     if (first.getGender() != c.getGender()) {
        //         return "Chalet dortoir non mixte (genre différent des occupants actuels)";
        //     }
        // }
        return null;
    }
}
