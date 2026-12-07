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

    // coefficient de vitesse/probabilite de salissure (1.0 par defaut, >1 pour entretien frequent)
    default double getDirtinessMultiplier() {
        return 1.0;
    }

    // degrade la proprete d'un cran sans boucler de BAD vers GOOD
    default void degrade() {
        if (getIndicator() == DegreeCleanliness.GOOD) {
            setIndicator(DegreeCleanliness.OK);
        } else if (getIndicator() == DegreeCleanliness.OK) {
            setIndicator(DegreeCleanliness.BAD);
        }
    }
}
