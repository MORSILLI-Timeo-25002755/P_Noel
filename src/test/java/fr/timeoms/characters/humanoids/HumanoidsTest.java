package fr.timeoms.characters.humanoids;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Confectionery;
import fr.timeoms.buildings.PostOffice;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HumanoidsTest {

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void capabilitiesMatrixMatchesSpecification() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 80, 10);

        Character elf = new Elf("Albin", Gender.MALE, 150, workshop, bus);
        Character postalElf = new PostalElf("Timbre", Gender.FEMALE, 110, workshop, bus);
        Character fairy = new ChristmasFairy("Étoile", Gender.FEMALE, 220, workshop, bus);
        Character child = new VisitorChild("Léo", Gender.MALE, 8, workshop, bus);

        assertTrue(elf instanceof Humanoid);
        assertTrue(elf instanceof Workable);
        assertTrue(elf instanceof Entertainable);
        assertTrue(elf instanceof FantasticBeing);

        assertTrue(postalElf instanceof Humanoid);
        assertTrue(postalElf instanceof Workable);
        assertFalse(postalElf instanceof Entertainable);
        assertFalse(postalElf instanceof FantasticBeing);

        assertTrue(fairy instanceof Humanoid);
        assertTrue(fairy instanceof Workable);
        assertFalse(fairy instanceof Entertainable);
        assertTrue(fairy instanceof FantasticBeing);

        assertTrue(child instanceof Humanoid);
        assertFalse(child instanceof Workable);
        assertTrue(child instanceof Entertainable);
        assertFalse(child instanceof FantasticBeing);
    }

    @Test
    void eachHumanoidEmitsCredibleSpeciesSound() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 80, 10);

        Elf elf = new Elf("Albin", Gender.MALE, 150, workshop, bus);
        PostalElf postalElf = new PostalElf("Timbre", Gender.FEMALE, 110, workshop, bus);
        ChristmasFairy fairy = new ChristmasFairy("Étoile", Gender.FEMALE, 220, workshop, bus);
        VisitorChild child = new VisitorChild("Léo", Gender.MALE, 8, workshop, bus);

        assertEquals(Elf.SPECIES_SOUND, elf.emitSound());
        assertEquals(PostalElf.SPECIES_SOUND, postalElf.emitSound());
        assertEquals(ChristmasFairy.SPECIES_SOUND, fairy.emitSound());
        assertEquals(VisitorChild.SPECIES_SOUND, child.emitSound());
    }

    @Test
    void visitorChildEntertainsAutomaticallyInAnyBuilding() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 80, 10);
        Confectionery confectionery = new Confectionery("Confiserie", 50, 10);

        VisitorChild child = new VisitorChild("Léo", Gender.MALE, 8, 100, workshop, bus);
        assertEquals(100, child.getChristmasMagic());

        assertTrue(child.moveTo(confectionery));
        assertEquals(100 + Entertainable.ENTERTAIN_MAGIC_GAIN, child.getChristmasMagic());

        assertTrue(child.entertainInCurrentBuilding());
        assertEquals(100 + 2 * Entertainable.ENTERTAIN_MAGIC_GAIN, child.getChristmasMagic());
    }

    @Test
    void visitorChildMagicCountsDoubleInClockTowerTotal() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 80, 10);
        ClockTower clockTower = ClockTower.getInstance();

        Elf elf = new Elf("Albin", Gender.MALE, 150, 100, workshop, bus);
        VisitorChild child = new VisitorChild("Léo", Gender.MALE, 8, 100, workshop, bus);

        assertEquals(100, elf.getEffectiveChristmasMagic());
        assertEquals(200, child.getEffectiveChristmasMagic());
        assertEquals(300, clockTower.calculateTotalMagic(List.of(workshop)));
        assertEquals(300, ClockTower.getTotal());

        child.entertain();
        assertEquals(108, child.getChristmasMagic());
        assertEquals(216, child.getEffectiveChristmasMagic());
        assertEquals(316, clockTower.calculateTotalMagic(List.of(workshop)));
        assertEquals(316, ClockTower.getTotal());
    }

    @Test
    void workshopAndPostOfficeFilterSpecificWorkerTypes() {
        SimulationEventBus bus = new SimulationEventBus();
        Workshop workshop = new Workshop("Atelier", 80, 10);
        PostOffice postOffice = new PostOffice("Poste", 60, 10);

        Elf elf = new Elf("Albin", Gender.MALE, 150, workshop, bus);
        ChristmasFairy fairy = new ChristmasFairy("Étoile", Gender.FEMALE, 220, workshop, bus);
        PostalElf postalElf = new PostalElf("Timbre", Gender.FEMALE, 110, workshop, bus);
        VisitorChild child = new VisitorChild("Léo", Gender.MALE, 8, workshop, bus);

        assertTrue(workshop.canWorkHere(elf));
        assertTrue(workshop.canWorkHere(fairy));
        assertFalse(workshop.canWorkHere(postalElf));
        assertFalse(workshop.canWorkHere(child));

        assertTrue(postalElf.moveTo(postOffice));
        assertTrue(elf.moveTo(postOffice));
        assertTrue(postOffice.canWorkHere(postalElf));
        assertFalse(postOffice.canWorkHere(elf));
    }
}
