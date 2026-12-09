package fr.timeoms.buildings;

import fr.timeoms.characters.Character;

import java.util.Set;

/** Bâtiment qui peut se salir et être nettoyé. */
public interface IMaintenable {

    /** @return l'état de propreté actuel */
    DegreeCleanliness getIndicator();
    /** @return les personnages présents */
    Set<Character> getCharacters();
    /** @param indicator nouvel état de propreté */
    void setIndicator(DegreeCleanliness indicator);

    /**
     * Nettoie le bâtiment s'il est sale et vide.
     *
     * @return le résultat de l'entretien
     */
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
    /** @return le coefficient de salissure, 1.0 par défaut */
    default double getDirtinessMultiplier() {
        return 1.0;
    }

    // degrade la proprete d'un cran sans boucler de BAD vers GOOD
    /** Salit le bâtiment d'un cran. */
    default void degrade() {
        setIndicator(getIndicator().degrade());
    }
}
