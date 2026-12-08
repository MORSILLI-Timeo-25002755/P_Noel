package fr.timeoms.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.village.SantaVillage;
import fr.timeoms.village.VillageInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameStateTest {
    private SimulationEventBus bus;
    private SantaVillage village;

    @BeforeEach
    void setUp() {
        bus = new SimulationEventBus();
        village = VillageInitializer.createDefaultVillage(bus);
    }

    @Test
    void defaultVillageContainsAllBuildingAndCharacterTypes() {
        Set<String> buildingTypes = new HashSet<>();
        for (Building b : village.getBuildings()) {
            buildingTypes.add(b.getClass().getSimpleName());
        }
        Set<String> characterTypes = new HashSet<>();
        village.getAllCharacters().forEach(c -> characterTypes.add(c.getClass().getSimpleName()));

        assertEquals(11, buildingTypes.size());
        assertEquals(8, characterTypes.size());
        assertTrue(village.getTotalCharacterCount() <= village.getMaxCapacity());
        assertTrue(village.getUsedArea() <= village.getMaxArea());
    }

    @Test
    void startingMagicIsBetweenDefeatAndVictory() {
        GameRules rules = VillageInitializer.defaultRules();
        int magic = village.getTotalChristmasMagic();

        assertTrue(magic > rules.defeatMagicThreshold());
        assertTrue(magic < rules.victoryMagicThreshold());
    }

    @Test
    void victoryWhenMagicReachesThreshold() {
        int magic = village.getTotalChristmasMagic();
        SimulationEngine engine = new SimulationEngine(village, new GameRules(magic, 0, 4), new Random(1));
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        engine.nextTurn();

        assertEquals(GameState.VICTORY_SANTA_TOUR, engine.getGameState());
        assertEquals(SimulationPhase.GAME_OVER, engine.getPhase());
        assertTrue(events.stream().anyMatch(e -> e.type() == EventType.VICTORY));
    }

    @Test
    void defeatWhenMagicFallsBelowThreshold() {
        int magic = village.getTotalChristmasMagic();
        SimulationEngine engine = new SimulationEngine(village, new GameRules(Integer.MAX_VALUE, magic * 2, 4), new Random(1));

        engine.nextTurn();

        assertEquals(GameState.DEFEAT_LOW_MAGIC, engine.getGameState());
        assertTrue(engine.isGameOver());
    }

    @Test
    void noMoreTurnsOnceTheGameIsOver() {
        int magic = village.getTotalChristmasMagic();
        SimulationEngine engine = new SimulationEngine(village, new GameRules(magic, 0, 4), new Random(1));

        engine.nextTurn();
        engine.nextTurn();

        assertEquals(1, engine.getTurn());
        assertEquals(1, engine.getSummary().turns());
    }

    @Test
    void santaBudgetComesFromTheRules() {
        new SimulationEngine(village, new GameRules(10_000, 0, 5), new Random(1));
        assertEquals(5, village.getSantaClaus().getMaxActionsPerTurn());
    }

    @Test
    void rulesRejectIncoherentThresholds() {
        assertThrows(IllegalArgumentException.class, () -> new GameRules(100, 100, 4));
        assertThrows(IllegalArgumentException.class, () -> new GameRules(100, 0, 0));
    }

    @Test
    void untouchedVillageNeverEndsInstantly() {
        SimulationEngine engine = new SimulationEngine(village, VillageInitializer.defaultRules(), new Random(7));
        engine.nextTurn();
        assertFalse(engine.isGameOver());
    }
}
