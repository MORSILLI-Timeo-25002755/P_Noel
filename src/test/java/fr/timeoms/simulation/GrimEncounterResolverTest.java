package fr.timeoms.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Playground;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.ChristmasFairy;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GrimEncounterResolverTest {

    private static class FixedRandom extends Random {
        private final double fixedDouble;
        private final int fixedInt;

        FixedRandom(double fixedDouble, int fixedInt) {
            this.fixedDouble = fixedDouble;
            this.fixedInt = fixedInt;
        }

        @Override
        public double nextDouble() {
            return fixedDouble;
        }

        @Override
        public int nextInt(int bound) {
            return Math.min(fixedInt, bound - 1);
        }
    }

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void noEncounterWithoutBothCreatureAndHumanoid() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);
        GrimEncounterResolver resolver = new GrimEncounterResolver(bus, new FixedRandom(0.0, 0));

        assertTrue(resolver.resolve(playground).isEmpty());

        new Elf("Albin", Gender.MALE, 120, playground, bus);
        assertTrue(resolver.resolve(playground).isEmpty());
    }

    @Test
    void targetPriorityIsRestingGreaterThanNoisyGreaterThanNormal() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);
        GrimEncounterResolver resolver = new GrimEncounterResolver(bus, new FixedRandom(0.0, 0));

        Elf restingElf = new Elf("Dormeur", Gender.MALE, 120, playground, bus);
        Elf noisyElf = new Elf("Bruyant", Gender.MALE, 120, playground, bus);
        Elf normalElf = new Elf("Calme", Gender.MALE, 120, playground, bus);

        restingElf.rest();
        noisyElf.emitSound();

        int restingWeight = resolver.getTargetWeight(restingElf);
        int noisyWeight = resolver.getTargetWeight(noisyElf);
        int normalWeight = resolver.getTargetWeight(normalElf);

        assertTrue(restingWeight > noisyWeight);
        assertTrue(noisyWeight > normalWeight);
    }

    @Test
    void lycanthropeHasHigherPredatorWeightAndEncounterProbability() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);
        GrimEncounterResolver resolver = new GrimEncounterResolver(bus, new FixedRandom(0.0, 0));

        Reindeer reindeer = new Reindeer("Rudolph", Gender.MALE, 10, playground, bus);
        Lycanthrope lycan = new Lycanthrope("Fenrir", Gender.MALE, 25, playground, bus);
        Elf elf = new Elf("Albin", Gender.MALE, 120, playground, bus);

        assertTrue(resolver.getPredatorWeight(lycan) > resolver.getPredatorWeight(reindeer));

        double probWithReindeer = resolver.computeEncounterProbability(List.of(reindeer), List.of(elf));
        double probWithLycan = resolver.computeEncounterProbability(List.of(lycan), List.of(elf));
        assertTrue(probWithLycan > probWithReindeer);

        elf.emitSound();
        double probNoisy = resolver.computeEncounterProbability(List.of(lycan), List.of(elf));
        elf.rest();
        double probResting = resolver.computeEncounterProbability(List.of(lycan), List.of(elf));
        assertTrue(probResting > probNoisy);
        assertTrue(probNoisy > probWithLycan);
    }

    @Test
    void grimEncounterRemovesVictimDropsWitnessMagicAndPublishesCriticalEvent() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Playground playground = new Playground("Aire de jeux", 100, 10);
        Lycanthrope lycan = new Lycanthrope("Fenrir", Gender.MALE, 25, 100, playground, bus);
        VisitorChild victim = new VisitorChild("Léo", Gender.MALE, 8, 100, playground, bus);
        ChristmasFairy witness = new ChristmasFairy("Étoile", Gender.FEMALE, 200, 120, playground, bus);

        // Total initial : lycan(100) + victim(100*2=200) + witness(120) = 420
        assertEquals(420, ClockTower.getTotal());

        GrimEncounterResolver resolver = new GrimEncounterResolver(bus, new FixedRandom(0.0, 0));
        GrimEncounterResult result = resolver.executeGrimEncounter(playground, lycan, victim);

        assertEquals(playground, result.building());
        assertEquals(lycan, result.predator());
        assertEquals(victim, result.victim());
        assertEquals(List.of(witness), result.witnesses());
        assertEquals(GrimEncounterResolver.GRIM_ENCOUNTER_MAGIC_LOSS, result.magicLossPerWitness());

        // Victime retirée du bâtiment et magie mise à 0
        assertNull(victim.getCurrentBuilding());
        assertFalse(playground.getCharacters().contains(victim));
        assertEquals(0, victim.getChristmasMagic());

        // Témoin subit la baisse drastique de magie
        assertEquals(120 - GrimEncounterResolver.GRIM_ENCOUNTER_MAGIC_LOSS, witness.getChristmasMagic());
        // Prédateur conserve sa magie
        assertEquals(100, lycan.getChristmasMagic());
        // Total ClockTower mis à jour immédiatement : 100 + 70 = 170
        assertEquals(170, ClockTower.getTotal());
        assertEquals(170, ClockTower.getInstance().calculateTotalMagic(List.of(playground)));

        // Événement critique GRIM_ENCOUNTER publié
        assertEquals(EventType.GRIM_ENCOUNTER, events.getLast().type());
        assertTrue(events.getLast().message().contains("Fenrir"));
        assertTrue(events.getLast().message().contains("Léo"));
    }

    @Test
    void resolveRespectsProbabilityThresholdDeterministically() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);
        new Lycanthrope("Fenrir", Gender.MALE, 25, 100, playground, bus);
        new Elf("Albin", Gender.MALE, 120, 100, playground, bus);

        GrimEncounterResolver neverTriggers = new GrimEncounterResolver(bus, new FixedRandom(0.99, 0));
        assertTrue(neverTriggers.resolve(playground).isEmpty());
        assertEquals(2, playground.numberOfCharacters());

        GrimEncounterResolver alwaysTriggers = new GrimEncounterResolver(bus, new FixedRandom(0.0, 0));
        Optional<GrimEncounterResult> result = alwaysTriggers.resolve(playground);
        assertTrue(result.isPresent());
        assertEquals(1, playground.numberOfCharacters());
    }
}
