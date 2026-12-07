package fr.timeoms.buildings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.timeoms.characters.Character;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BuildingSocleTest {

    @BeforeEach
    void resetSingletons() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
    }

    @Test
    void degreeCleanlinessDegradeDoesNotWrapToGoodAndCleanRestoresGood() {
        assertEquals(DegreeCleanliness.OK, DegreeCleanliness.GOOD.degrade());
        assertEquals(DegreeCleanliness.BAD, DegreeCleanliness.OK.degrade());
        assertEquals(DegreeCleanliness.BAD, DegreeCleanliness.BAD.degrade());

        assertEquals(DegreeCleanliness.GOOD, DegreeCleanliness.BAD.clean());
        assertEquals(DegreeCleanliness.GOOD, DegreeCleanliness.OK.clean());
        assertEquals(DegreeCleanliness.GOOD, DegreeCleanliness.GOOD.clean());
    }

    @Test
    void clockTowerAndSantaHouseHaveZeroCapacity() {
        assertEquals(0, ClockTower.getInstance().getCapacity());
        assertEquals(0, SantaHouse.getInstance().getCapacity());
    }

    @Test
    void buildingCharactersSetIsUnmodifiable() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        assertThrows(UnsupportedOperationException.class, () -> workshop.getCharacters().add((Character) null));
    }

    @Test
    void maintainableDegradeAndMaintainWorkCorrectly() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        assertEquals(MaintenanceResult.ALREADY_CLEAN, workshop.maintain());

        workshop.degrade();
        assertEquals(DegreeCleanliness.OK, workshop.getIndicator());
        workshop.degrade();
        assertEquals(DegreeCleanliness.BAD, workshop.getIndicator());
        workshop.degrade();
        assertEquals(DegreeCleanliness.BAD, workshop.getIndicator());

        assertEquals(MaintenanceResult.DONE, workshop.maintain());
        assertEquals(DegreeCleanliness.GOOD, workshop.getIndicator());
    }
}
