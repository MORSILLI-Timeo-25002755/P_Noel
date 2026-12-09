package fr.timeoms.characters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CharacterTest {

    private static class TestHumanoid extends Humanoid {
        TestHumanoid(String name, Gender gender, int age, int christmasMagic,
                     Building current, SimulationEventBus eventBus) {
            super(name, gender, age, christmasMagic, current, eventBus);
        }

        @Override
        public String getSound() {
            return "Ho ho !";
        }
    }

    private static class TestCreature extends Creature {
        TestCreature(String name, Gender gender, int age, int christmasMagic,
                     Building current, SimulationEventBus eventBus) {
            super(name, gender, age, christmasMagic, current, eventBus);
        }

        @Override
        public String getSound() {
            return "Brrr !";
        }
    }

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void constructorValidatesParameters() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 50, 5);

        assertThrows(IllegalArgumentException.class,
                () -> new TestHumanoid("   ", Gender.MALE, 20, 50, workshop, bus));
        assertThrows(IllegalArgumentException.class,
                () -> new TestHumanoid("Lutin", null, 20, 50, workshop, bus));
        assertThrows(IllegalArgumentException.class,
                () -> new TestHumanoid("Lutin", Gender.MALE, -1, 50, workshop, bus));
        assertThrows(IllegalArgumentException.class,
                () -> new TestHumanoid("Lutin", Gender.MALE, 20, -10, workshop, bus));
        assertThrows(IllegalArgumentException.class,
                () -> new TestHumanoid("Lutin", Gender.MALE, 20, 1500, workshop, bus));
    }

    @Test
    void humanoidAndCreatureHierarchyIsStrictlyTyped() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 50, 5);
        Enclosure enclosure = new Enclosure("Enclos", 80, 5, true);
        DormitoryChalet dormitory = new DormitoryChalet("Dortoir", 60, 5);

        Character maleElf = new TestHumanoid("Lutin", Gender.MALE, 42, 100, workshop, bus);
        Character femaleFairy = new TestHumanoid("Fée", Gender.FEMALE, 35, 100, workshop, bus);
        Character reindeer = new TestCreature("Renne", Gender.MALE, 12, 80, enclosure, bus);

        assertInstanceOf(Humanoid.class, maleElf);
        assertInstanceOf(Creature.class, reindeer);
        assertFalse(maleElf instanceof Creature);
        assertFalse(reindeer instanceof Humanoid);

        assertTrue(maleElf.moveTo(dormitory));
        assertFalse(femaleFairy.moveTo(dormitory), "Le dortoir doit refuser la mixité");
        assertFalse(reindeer.moveTo(dormitory), "Le dortoir doit refuser les créatures");
        assertFalse(reindeer.moveTo(workshop), "L'atelier doit refuser les créatures");
        assertFalse(maleElf.moveTo(enclosure), "L'enclos doit refuser les humanoïdes");
    }

    @Test
    void moveToUpdatesCurrentBuildingWhenAcceptedAndKeepsCurrentWhenRejected() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop origin = new Workshop("Atelier A", 50, 5);
        Workshop destination = new Workshop("Atelier B", 50, 5);
        ClockTower clockTower = ClockTower.getInstance();
        TestHumanoid character = new TestHumanoid("Lutin", Gender.MALE, 42, 100, origin, bus);

        assertTrue(character.moveTo(destination));
        assertEquals(destination, character.getCurrentBuilding());
        assertFalse(origin.getCharacters().contains(character));
        assertTrue(destination.getCharacters().contains(character));

        assertFalse(character.moveTo(clockTower));
        assertEquals(destination, character.getCurrentBuilding());
        assertTrue(destination.getCharacters().contains(character));
        assertFalse(clockTower.getCharacters().contains(character));
    }

    @Test
    void emitSoundLogsEventAndMarksCharacterNoisyUntilReset() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestHumanoid character = new TestHumanoid("Lutin", Gender.MALE, 42, 100, workshop, bus);

        assertFalse(character.isNoisy());
        String sound = character.emitSound();

        assertEquals("Ho ho !", sound);
        assertTrue(character.isNoisy());
        assertEquals(EventType.INFO, events.getLast().type());
        assertTrue(events.getLast().message().contains("Ho ho !"));

        character.resetNoisy();
        assertFalse(character.isNoisy());
    }

    @Test
    void fatigueAndRestStateRemainCoherent() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestHumanoid character = new TestHumanoid("Lutin", Gender.MALE, 42, 100, workshop, bus);

        assertTrue(character.isActive());
        assertFalse(character.isResting());

        character.increaseTiredness(Character.MAX_TIREDNESS);
        assertTrue(character.isExhausted());
        assertTrue(character.isResting(), "Un personnage épuisé doit basculer automatiquement en repos");

        character.rest();
        assertEquals(Character.MAX_TIREDNESS - Character.DEFAULT_REST_RECOVERY, character.getTiredness());
        assertFalse(character.isExhausted());

        character.activate();
        assertTrue(character.isActive());
        assertFalse(character.isResting());
    }

    @Test
    void eatWorksWhenActiveAndIsRejectedWhenResting() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestHumanoid character = new TestHumanoid("Lutin", Gender.MALE, 42, 50, workshop, bus);
        character.increaseHungriness(50);

        assertTrue(character.eat(Food.BISCUIT));
        assertEquals(50 - Food.BISCUIT.getNutritionalValue(), character.getHungriness());

        character.rest();
        events.clear();

        int hungerBeforeRestEat = character.getHungriness();
        assertFalse(character.eat(Food.OATMEAL));
        assertEquals(hungerBeforeRestEat, character.getHungriness());
        assertEquals(1, events.size());
        assertEquals(EventType.WARNING, events.getFirst().type());
    }

    @Test
    void increaseAndDecreaseMagicClampBetweenZeroAndMax() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestHumanoid character = new TestHumanoid("Lutin", Gender.MALE, 42, 950, workshop, bus);

        character.increaseMagic(200);
        assertEquals(Character.MAX_CHRISTMAS_MAGIC, character.getChristmasMagic());
        assertEquals(Character.MAX_CHRISTMAS_MAGIC, ClockTower.getTotal());

        character.decreaseMagic(1500);
        assertEquals(Character.MIN_CHRISTMAS_MAGIC, character.getChristmasMagic());
        assertEquals(Character.MIN_CHRISTMAS_MAGIC, ClockTower.getTotal());
    }

    @Test
    void characterHierarchyIsSealed() {
        assertTrue(Character.class.isSealed());
        assertEquals(List.of(Humanoid.class, Creature.class), List.of(Character.class.getPermittedSubclasses()));
        assertFalse(Humanoid.class.isSealed());
    }
}
