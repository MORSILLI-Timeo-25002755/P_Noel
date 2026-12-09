package fr.timeoms.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.village.SantaVillage;
import fr.timeoms.village.VillageInitializer;
import org.junit.jupiter.api.Test;

// la barre de statut JavaFX n'affiche que ce record : on teste donc ses valeurs ici, sans fenetre
class VillageStatusTest {

    private static VillageStatus status(int magic) {
        return new VillageStatus(1, "Jour 1 - 08:00", false, magic, 2000, 4000, 10, 40, 500, 1200, 4, 4);
    }

    @Test
    void magicGaugeGoesFromDefeatToVictoryThreshold() {
        assertEquals(0.0, status(2000).magicProgress());
        assertEquals(0.5, status(3000).magicProgress());
        assertEquals(1.0, status(4000).magicProgress());
        assertEquals(0.0, status(1500).magicProgress());
        assertEquals(1.0, status(9000).magicProgress());
        assertTrue(status(2400).isMagicCritical());
        assertFalse(status(3000).isMagicCritical());
    }

    @Test
    void engineStatusFollowsTurnsAndSantaActions() {
        SantaVillage village = VillageInitializer.createDefaultVillage(new SimulationEventBus());
        SimulationEngine engine = new SimulationEngine(village, VillageInitializer.defaultRules(), new Random(1));

        VillageStatus start = engine.getStatus();
        assertEquals(0, start.turn());
        assertEquals("Jour 1 - 08:00", start.clock());
        assertEquals(village.getTotalChristmasMagic(), start.totalMagic());
        assertEquals(VillageInitializer.VICTORY_MAGIC_THRESHOLD, start.victoryThreshold());
        assertEquals(village.getTotalCharacterCount(), start.characters());
        assertEquals(VillageInitializer.MAX_CAPACITY, start.maxCapacity());
        assertEquals(village.getUsedArea(), start.usedArea());
        assertEquals(VillageInitializer.ACTIONS_PER_TURN, start.remainingActions());

        Building dirty = village.getBuildings().stream()
                .filter(b -> b.isMaintainable() && b.numberOfCharacters() == 0)
                .findFirst().orElseThrow();
        dirty.setIndicator(DegreeCleanliness.BAD);
        village.getSantaClaus().requestMaintenance(dirty);
        assertEquals(VillageInitializer.ACTIONS_PER_TURN - 1, engine.getStatus().remainingActions());

        engine.nextTurn();
        VillageStatus next = engine.getStatus();
        assertEquals(1, next.turn());
        assertEquals("Jour 1 - 12:00", next.clock());
        assertEquals(VillageInitializer.ACTIONS_PER_TURN, next.remainingActions());
    }
}
