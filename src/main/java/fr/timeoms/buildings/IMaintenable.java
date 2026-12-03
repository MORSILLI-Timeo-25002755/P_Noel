package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;

import java.util.HashSet;

public interface IMaintenable {

    DegreeCleanliness getIndicator();
    HashSet<ICharacter> getCharacters();
    void setIndicator(DegreeCleanliness indicator);

    // TODO A : créer un enum MaintenanceResult { DONE, NOT_MAINTAINABLE, ALREADY_CLEAN, NOT_EMPTY }
    // TODO B : maintain() retourne MaintenanceResult (plus de void)
    // TODO C : supprimer les System.out.println (retourner le résultat à la place)
    // TODO D : ordre des tests : déjà propre (== GOOD) -> pas vide -> setIndicator(GOOD) (et non next()) -> DONE
    // TODO E : "sale" = != GOOD (pas seulement BAD)
    // TODO F : getCharacters() doit retourner Set<ICharacter> (comme dans Building)
    default void maintain() {
        if(getIndicator().equals(DegreeCleanliness.BAD))  {
            if(getCharacters().isEmpty()) {
                setIndicator(getIndicator().next());
                System.out.println("Entretient effectué !");
            } else
                System.out.println("Il y a encore des personnes !");
        } else
            System.out.println("La salle est relativement propre !");
    }
}
