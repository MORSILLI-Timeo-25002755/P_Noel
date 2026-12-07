package fr.timeoms.buildings;

import fr.timeoms.characters.Character;

import java.util.Set;

public interface IMaintenable {

    DegreeCleanliness getIndicator();
    Set<Character> getCharacters();
    void setIndicator(DegreeCleanliness indicator);

    default MaintenanceResult maintain() {
        if (!getIndicator().equals(DegreeCleanliness.GOOD)) {
            if (getCharacters().isEmpty()) {
                setIndicator(getIndicator().clean());
                return MaintenanceResult.DONE;
            } else {
                return MaintenanceResult.NOT_EMPTY;
            }
        } else {
            return MaintenanceResult.ALREADY_CLEAN;
        }
    }

    // coefficient de vitesse/probabilite de salissure (1.0 par defaut, >1 pour entretien frequent)
    default double getDirtinessMultiplier() {
        return 1.0;
    }

    // degrade la proprete d'un cran sans boucler de BAD vers GOOD
    default void degrade() {
        setIndicator(getIndicator().degrade());
    }
}
