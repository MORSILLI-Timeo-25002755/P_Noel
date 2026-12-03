package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;

import java.util.Set;

public interface IMaintenable {

    DegreeCleanliness getIndicator();
    Set<ICharacter> getCharacters();
    void setIndicator(DegreeCleanliness indicator);

    default MaintenanceResult maintain() {
        if(!getIndicator().equals(DegreeCleanliness.GOOD))  {
            if(getCharacters().isEmpty()) {
                setIndicator(DegreeCleanliness.GOOD);
                return MaintenanceResult.DONE;
            } else
                return MaintenanceResult.NOT_EMPTY;
        } else
            return MaintenanceResult.ALREADY_CLEAN;
    }
}
