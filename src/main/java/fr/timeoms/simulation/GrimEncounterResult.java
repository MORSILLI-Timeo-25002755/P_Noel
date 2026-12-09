package fr.timeoms.simulation;

import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Humanoid;

/**
 * Résultat d'une rencontre funèbre : lieu, prédateur, victime et témoins.
 *
 * @param building            bâtiment où elle a eu lieu
 * @param predator            créature qui a attaqué
 * @param victim              humanoïde victime
 * @param witnesses           humanoïdes témoins
 * @param magicLossPerWitness magie perdue par chaque témoin
 */
public record GrimEncounterResult(
        Building building,
        Creature predator,
        Humanoid victim,
        List<Humanoid> witnesses,
        int magicLossPerWitness
) {
    /** Copie défensive de la liste des témoins. */
    public GrimEncounterResult {
        witnesses = witnesses == null ? List.of() : List.copyOf(witnesses);
    }
}
