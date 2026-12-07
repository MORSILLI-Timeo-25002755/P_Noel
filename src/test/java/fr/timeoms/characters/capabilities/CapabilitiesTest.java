package fr.timeoms.characters.capabilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.MagicSchool;
import fr.timeoms.buildings.Playground;
import fr.timeoms.buildings.ToyShop;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CapabilitiesTest {

    private static class TestElf extends Humanoid implements Workable, Entertainable, FantasticBeing {
        private Building workLocation;

        TestElf(String name, Building current, SimulationEventBus eventBus) {
            super(name, Gender.MALE, 120, 100, current, eventBus);
            this.workLocation = current;
        }

        @Override
        public String getSound() {
            return "Youpi !";
        }

        @Override
        public Building getWorkLocation() {
            return workLocation;
        }

        @Override
        public void setWorkLocation(Building workLocation) {
            this.workLocation = workLocation;
        }
    }

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void workIncreasesMagicAdjustsStatsAndTracksWorkingState() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        ToyShop toyShop = new ToyShop("Boutique", 40, 5);
        TestElf elf = new TestElf("Lutin", workshop, bus);

        assertFalse(elf.isWorking());
        assertTrue(elf.work());
        assertTrue(elf.isWorking());
        assertEquals(100 + Workable.WORK_MAGIC_GAIN, elf.getChristmasMagic());
        assertEquals(Workable.WORK_TIREDNESS_COST, elf.getTiredness());
        assertEquals(Workable.WORK_HUNGRINESS_COST, elf.getHungriness());
        assertEquals(EventType.INFO, events.getLast().type());

        assertTrue(elf.moveTo(toyShop));
        assertFalse(elf.isWorking(), "Se déplacer doit réinitialiser l'état isWorking");

        assertTrue(elf.work());
        assertTrue(elf.isWorking());
        elf.rest();
        assertFalse(elf.isWorking(), "Se reposer doit réinitialiser l'état isWorking");
    }

    @Test
    void activitiesAreBlockedWhileRestingOrExhausted() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Workshop workshop = new Workshop("Atelier", 50, 5);
        TestElf elf = new TestElf("Lutin", workshop, bus);

        elf.rest();
        events.clear();
        int magicBefore = elf.getChristmasMagic();

        assertFalse(elf.work());
        assertFalse(elf.entertain());
        assertFalse(elf.behaveAsFantasticBeing());
        assertEquals(magicBefore, elf.getChristmasMagic());
        assertEquals(3, events.size());
        assertTrue(events.stream().allMatch(e -> e.type() == EventType.WARNING));
    }

    @Test
    void entertainAndBehaveAsFantasticBeingIncreaseMagicWhenActive() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);
        TestElf elf = new TestElf("Lutin", playground, bus);

        assertTrue(elf.entertain());
        assertEquals(100 + Entertainable.ENTERTAIN_MAGIC_GAIN, elf.getChristmasMagic());

        assertTrue(elf.behaveAsFantasticBeing());
        assertEquals(
                100 + Entertainable.ENTERTAIN_MAGIC_GAIN + FantasticBeing.FANTASTIC_MAGIC_GAIN,
                elf.getChristmasMagic()
        );
        assertEquals(elf.getChristmasMagic(), ClockTower.getTotal());
    }

    @Test
    void buildingsRecognizeCapabilitiesInterfaces() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 50, 5);
        ToyShop toyShop = new ToyShop("Boutique", 40, 5);
        MagicSchool magicSchool = new MagicSchool("École", 60, 5);
        Playground playground = new Playground("Aire", 80, 10);

        TestElf elf = new TestElf("Lutin", workshop, bus);
        assertTrue(workshop.canWorkHere(elf));

        assertTrue(elf.moveTo(toyShop));
        assertTrue(toyShop.canEntertainHere(elf));

        assertTrue(elf.moveTo(magicSchool));
        assertTrue(magicSchool.canBehaveAsFantasticBeingHere(elf));

        assertTrue(elf.moveTo(playground));
        assertTrue(playground.canEntertainHere(elf));
        assertTrue(playground.canBehaveAsFantasticBeingHere(elf));
    }
}
