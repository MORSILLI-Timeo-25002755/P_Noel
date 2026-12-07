package fr.timeoms.characters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CharacterTest {

    private static class TestCharacter extends Character {
        TestCharacter(String name, int christmasMagic, Building current, SimulationEventBus eventBus) {
            super(name, "M", 42, christmasMagic, current, eventBus);
        }

        @Override
        public void sound() {
            // no-op pour les tests
        }
    }

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void moveUpdatesCurrentBuildingWhenAccepted() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop origin = new Workshop("Atelier A", 50, 5);
        Workshop destination = new Workshop("Atelier B", 50, 5);
        TestCharacter character = new TestCharacter("Lutin", 100, origin, bus);

        assertTrue(character.move(destination));
        assertEquals(destination, character.getCurrentBuilding());
        assertFalse(origin.getCharacters().contains(character));
        assertTrue(destination.getCharacters().contains(character));
    }

    @Test
    void moveKeepsCurrentBuildingWhenRejected() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop origin = new Workshop("Atelier A", 50, 5);
        ClockTower clockTower = ClockTower.getInstance();
        TestCharacter character = new TestCharacter("Lutin", 100, origin, bus);

        assertFalse(character.move(clockTower));
        assertEquals(origin, character.getCurrentBuilding());
        assertTrue(origin.getCharacters().contains(character));
        assertFalse(clockTower.getCharacters().contains(character));
    }

    @Test
    void setStateLogsInfoOnChangeAndWarningOnDuplicate() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestCharacter character = new TestCharacter("Lutin", 50, workshop, bus);

        character.setState(CharacterState.ACTIVITY);
        assertEquals(EventType.WARNING, events.getLast().type());

        character.setState(CharacterState.REST);
        assertEquals(CharacterState.REST, character.getState());
        assertEquals(EventType.INFO, events.getLast().type());

        character.setState(CharacterState.REST);
        assertEquals(EventType.WARNING, events.getLast().type());
    }

    @Test
    void eatWhileRestingLogsWarning() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestCharacter character = new TestCharacter("Lutin", 50, workshop, bus);
        character.setState(CharacterState.REST);
        events.clear();

        character.eat(Food.BISCUIT);
        assertEquals(1, events.size());
        assertEquals(EventType.WARNING, events.getFirst().type());
    }

    @Test
    void addChristmasMagicClampsBetweenZeroAndThousand() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestCharacter character = new TestCharacter("Lutin", 950, workshop, bus);

        character.addChristmasMagic(200);
        assertEquals(1000, character.getChristmasMagic());
        assertEquals(1000, ClockTower.getTotal());

        character.addChristmasMagic(-1500);
        assertEquals(0, character.getChristmasMagic());
        assertEquals(0, ClockTower.getTotal());
    }
}
