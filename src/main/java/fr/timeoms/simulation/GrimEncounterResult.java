package fr.timeoms.simulation;

import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Humanoid;

public record GrimEncounterResult(
        Building building,
        Creature predator,
        Humanoid victim,
        List<Humanoid> witnesses,
        int magicLossPerWitness
) {
    public GrimEncounterResult {
        witnesses = witnesses == null ? List.of() : List.copyOf(witnesses);
    }
}
