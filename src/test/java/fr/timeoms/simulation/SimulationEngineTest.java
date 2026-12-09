package fr.timeoms.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.MagicSchool;
import fr.timeoms.buildings.Playground;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.santa.SantaClaus;
import fr.timeoms.village.SantaVillage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SimulationEngineTest {

    // 0.0 = tous les evenements aleatoires arrivent, 0.99 = aucun
    private static class FixedRandom extends Random {
        private final double fixedDouble;

        FixedRandom(double fixedDouble) {
            this.fixedDouble = fixedDouble;
        }

        @Override
        public double nextDouble() {
            return fixedDouble;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }

    private SimulationEventBus bus;
    private SantaVillage village;

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
        SantaClaus.resetInstance();
        bus = new SimulationEventBus();
        village = new SantaVillage(2000, 50, bus);
        village.addBuilding(ClockTower.getInstance());
    }

    @Test
    void nextTurnAdvancesClockAndGivesHandBackToSanta() {
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.99));
        List<Integer> notifiedTurns = new ArrayList<>();
        engine.addTurnListener(e -> notifiedTurns.add(e.getTurn()));
        SantaClaus santa = village.getSantaClaus();
        santa.setMaxActionsPerTurn(1);
        Workshop dirty = new Workshop("Atelier", 50, 5, DegreeCleanliness.BAD);
        village.addBuilding(dirty);
        santa.requestMaintenance(dirty);
        assertFalse(santa.hasActionsLeft());

        engine.nextTurn();

        assertEquals(1, engine.getTurn());
        assertEquals(8 + SimulationEngine.HOURS_PER_TURN, engine.getClock().getCurrentTime().getHour());
        assertTrue(engine.isPlayerTurn());
        assertTrue(santa.hasActionsLeft());
        assertEquals(List.of(1), notifiedTurns);
    }

    @Test
    void eachTurnIsPublishedOnTheEventBus() {
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.99));

        engine.nextTurn();
        engine.nextTurn();

        assertEquals(2, events.stream().filter(e -> e.type() == EventType.NEW_TURN).count());
    }

    @Test
    void manyTurnsRunQuicklySoJavaFxThreadNeverFreezes() {
        Workshop workshop = new Workshop("Atelier", 50, 10);
        village.addBuilding(workshop);
        for (int i = 0; i < 10; i++) {
            village.welcomeCharacter(new Elf("Lutin " + i, Gender.MALE, 100, null, bus), workshop);
        }
        SimulationEngine engine = new SimulationEngine(village, new Random(42));

        assertTimeoutPreemptively(Duration.ofMillis(500), () -> {
            for (int i = 0; i < 100; i++) {
                engine.nextTurn();
            }
        });
        assertEquals(100, engine.getTurn());
    }

    @Test
    void charactersGetHungryAndStarvingCostsMagic() {
        Workshop workshop = new Workshop("Atelier", 50, 5, DegreeCleanliness.BAD);
        village.addBuilding(workshop);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, bus);
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.99));

        engine.nextTurn();
        assertEquals(SimulationEngine.HUNGER_PER_TURN, elf.getHungriness());

        elf.increaseHungriness(Character.MAX_HUNGRINESS);
        int before = elf.getChristmasMagic();
        engine.nextTurn();
        assertEquals(before - SimulationEngine.STARVING_MAGIC_LOSS, elf.getChristmasMagic());
    }

    @Test
    void randomEventsHappenWhenRandomAllowsThem() {
        Playground playground = new Playground("Aire de jeux", 100, 10);
        Workshop emptyWorkshop = new Workshop("Atelier vide", 50, 5);
        Storage storage = new Storage("Réserve");
        village.addBuilding(playground);
        village.addBuilding(emptyWorkshop);
        village.addBuilding(storage);
        Elf elf = new Elf("Albin", Gender.MALE, 120, playground, bus);
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.0));

        engine.nextTurn();

        assertEquals(DegreeCleanliness.OK, playground.getIndicator());
        assertEquals(DegreeCleanliness.GOOD, emptyWorkshop.getIndicator());
        assertFalse(storage.isEmpty());
        assertTrue(elf.isPrankster());
        assertTrue(elf.isNoisy());
    }

    @Test
    void nothingRandomHappensWhenRandomRefusesEverything() {
        Playground playground = new Playground("Aire de jeux", 100, 10);
        Storage storage = new Storage("Réserve");
        village.addBuilding(playground);
        village.addBuilding(storage);
        Elf elf = new Elf("Albin", Gender.MALE, 120, playground, bus);
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.99));

        engine.nextTurn();

        assertEquals(DegreeCleanliness.GOOD, playground.getIndicator());
        assertTrue(storage.isEmpty());
        assertFalse(elf.isPrankster());
    }

    @Test
    void snowmanMeltsAfterTooManyTurnsIndoors() {
        MagicSchool school = new MagicSchool("École de magie", 50, 5, DegreeCleanliness.BAD);
        village.addBuilding(school);
        LivingSnowman snowman = new LivingSnowman("Flocon", Gender.MALE, 2, null, bus);
        assertTrue(snowman.moveTo(school));
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.99));

        for (int i = 0; i <= LivingSnowman.MAX_INDOOR_TURNS; i++) {
            engine.nextTurn();
        }

        assertTrue(snowman.isMelted());
        assertEquals(0, village.getTotalCharacterCount());
    }

    @Test
    void matingSeasonIsDetectedOnLastDayOfCycle() {
        ClockTower clock = ClockTower.getInstance();
        assertFalse(clock.isMatingSeason());
        clock.setCurrentDay(ClockTower.MATING_SEASON_CYCLE_DAYS);
        assertTrue(clock.isMatingSeason());
    }

    @Test
    void magicHistoryKeepsOneValuePerTurn() {
        SimulationEngine engine = new SimulationEngine(village, new FixedRandom(0.99));
        assertEquals(1, engine.getMagicHistory().size());
        for (int i = 0; i < SimulationEngine.HISTORY_SIZE + 5; i++) {
            engine.nextTurn();
        }
        assertEquals(SimulationEngine.HISTORY_SIZE, engine.getMagicHistory().size());
        assertEquals(village.getTotalChristmasMagic(), engine.getMagicHistory().latest());
    }
}
