package fr.timeoms.buildings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.NorthernSpirit;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.ChristmasFairy;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.foods.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BuildingsTest {

    @BeforeEach
    void resetSingletons() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
    }

    @Test
    void zeroCapacityBuildingsWelcomeNobody() {
        Elf elf = new Elf("Albin", Gender.MALE, 120, null, null);

        assertFalse(SantaHouse.getInstance().canAccept(elf));
        assertFalse(ClockTower.getInstance().canAccept(elf));
        assertFalse(new Storage("Réserve").canAccept(elf));
    }

    @Test
    void capacityIsNeverExceeded() {
        Workshop workshop = new Workshop("Atelier", 50, 1);
        new Elf("Albin", Gender.MALE, 120, workshop, null);
        Elf second = new Elf("Basile", Gender.MALE, 110, null, null);

        assertFalse(second.moveTo(workshop));
        assertEquals(1, workshop.numberOfCharacters());
    }

    @Test
    void dormitoryIsNotMixedAndOnlyForHumanoids() {
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 4);
        new Elf("Albin", Gender.MALE, 120, chalet, null);

        assertFalse(chalet.canAccept(new ChristmasFairy("Clochette", Gender.FEMALE, 300, null, null)));
        assertFalse(chalet.canAccept(new Reindeer("Tornade", Gender.MALE, 5, null, null)));
        assertTrue(chalet.canAccept(new Elf("Basile", Gender.MALE, 110, null, null)));
    }

    @Test
    void enclosureKeepsASingleSpecies() {
        Enclosure enclosure = new Enclosure("Enclos", 80, 4, true);
        new Reindeer("Tornade", Gender.FEMALE, 5, enclosure, null);

        assertFalse(enclosure.canAccept(new NorthernSpirit("Boréal", Gender.MALE, 500, null, null)));
        assertTrue(enclosure.canAccept(new Reindeer("Comète", Gender.MALE, 8, null, null)));
        assertFalse(enclosure.canAccept(new Elf("Albin", Gender.MALE, 120, null, null)));
    }

    @Test
    void storageRespectsMaxQuantityAndNeverGetsDirty() {
        Storage storage = new Storage("Réserve", 40, 3);

        assertEquals(3, storage.addFood(Food.CANDY, 10));
        assertTrue(storage.isFull(Food.CANDY));
        assertTrue(storage.consumeFood(Food.CANDY));
        assertEquals(2, storage.getQuantity(Food.CANDY));

        storage.setIndicator(DegreeCleanliness.BAD);
        assertEquals(DegreeCleanliness.GOOD, storage.getIndicator());
        assertFalse(storage.isMaintainable());
    }

    @Test
    void maintenanceNeedsADirtyAndEmptyBuilding() {
        Workshop workshop = new Workshop("Atelier", 50, 5, DegreeCleanliness.BAD);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);

        assertEquals(MaintenanceResult.NOT_EMPTY, workshop.maintain());
        workshop.removeCharacter(elf);
        assertEquals(MaintenanceResult.DONE, workshop.maintain());
        assertEquals(MaintenanceResult.ALREADY_CLEAN, workshop.maintain());
    }

    @Test
    void playgroundIsAlwaysOpenAndGetsDirtyTwiceAsFast() {
        Playground playground = new Playground("Aire de jeux", 100, 10);
        playground.setOpen(false);

        assertTrue(playground.isOpen());
        assertEquals(2 * new Workshop("Atelier", 50, 5).getDirtinessMultiplier(), playground.getDirtinessMultiplier());
    }
}
