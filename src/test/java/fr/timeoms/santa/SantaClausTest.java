package fr.timeoms.santa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.DominationRank;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.Elf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SantaClausTest {
    private SantaClaus santa;

    @BeforeEach
    void resetSingletons() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
        SantaClaus.resetInstance();
        santa = SantaClaus.getInstance();
    }

    @Test
    void santaClausIsUnique() {
        assertSame(santa, SantaClaus.getInstance());
    }

    @Test
    void examineBuildingGivesItsCharacteristicsAndCharacters() {
        Workshop workshop = new Workshop("Atelier", 50, 5, DegreeCleanliness.OK);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);

        BuildingReport report = santa.examineBuilding(workshop);

        assertEquals("Atelier", report.name());
        assertEquals("Workshop", report.type());
        assertEquals(1, report.occupants());
        assertEquals(DegreeCleanliness.OK, report.cleanliness());
        assertTrue(report.characters().contains(elf));
        assertEquals(santa.getMaxActionsPerTurn(), santa.getRemainingActions());
    }

    @Test
    void maintenanceIsRefusedWhenBuildingIsNotEmptyOrAlreadyClean() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        assertFalse(santa.requestMaintenance(workshop).success());

        workshop.setIndicator(DegreeCleanliness.BAD);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);
        ActionResult result = santa.requestMaintenance(workshop);

        assertFalse(result.success());
        assertTrue(result.message().contains("vide"));
        assertTrue(workshop.getCharacters().contains(elf));
        assertEquals(santa.getMaxActionsPerTurn(), santa.getRemainingActions());
    }

    @Test
    void maintenanceOfDirtyEmptyBuildingConsumesOneAction() {
        Workshop workshop = new Workshop("Atelier", 50, 5, DegreeCleanliness.BAD);

        ActionResult result = santa.requestMaintenance(workshop);

        assertTrue(result.success());
        assertEquals(DegreeCleanliness.GOOD, workshop.getIndicator());
        assertEquals(santa.getMaxActionsPerTurn() - 1, santa.getRemainingActions());
    }

    @Test
    void storageCannotBeMaintained() {
        assertFalse(santa.requestMaintenance(new Storage("Réserve")).success());
    }

    @Test
    void transferMovesCharacterAndRespectsTargetConstraints() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 4);
        Enclosure enclosure = new Enclosure("Enclos", 80, 4, true);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);
        Reindeer reindeer = new Reindeer("Tornade", Gender.FEMALE, 5, enclosure, null);

        assertTrue(santa.transferCharacter(elf, workshop, chalet).success());
        assertSame(chalet, elf.getCurrentBuilding());

        ActionResult refused = santa.transferCharacter(reindeer, enclosure, workshop);
        assertFalse(refused.success());
        assertSame(enclosure, reindeer.getCurrentBuilding());
        assertEquals(santa.getMaxActionsPerTurn() - 1, santa.getRemainingActions());
    }

    @Test
    void transferFailsIfCharacterIsNotInSource() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 4);
        Elf elf = new Elf("Albin", Gender.MALE, 120, chalet, null);

        assertFalse(santa.transferCharacter(elf, workshop, chalet).success());
    }

    @Test
    void onlySolitaryLycanthropeCanBeMovedAlone() {
        Enclosure first = new Enclosure("Enclos nord", 80, 4, true);
        Enclosure second = new Enclosure("Enclos sud", 80, 4, true);
        Lycanthrope lycan = new Lycanthrope("Fenrir", Gender.MALE, 30, first, null);

        new Pack("Meute", null).addLycanthrope(lycan, DominationRank.BETA);
        assertFalse(santa.transferCharacter(lycan, first, second).success());

        lycan.leavePack();
        assertTrue(santa.transferCharacter(lycan, first, second).success());
        assertSame(second, lycan.getCurrentBuilding());
    }

    @Test
    void actionBudgetIsLimitedAndResetEachTurn() {
        santa.setMaxActionsPerTurn(1);
        Workshop first = new Workshop("Atelier 1", 50, 5, DegreeCleanliness.BAD);
        Workshop second = new Workshop("Atelier 2", 50, 5, DegreeCleanliness.BAD);

        assertTrue(santa.requestMaintenance(first).success());
        assertFalse(santa.hasActionsLeft());
        assertFalse(santa.requestMaintenance(second).success());

        santa.startNewTurn();
        assertTrue(santa.requestMaintenance(second).success());
        assertThrows(IllegalArgumentException.class, () -> santa.setMaxActionsPerTurn(0));
    }
}
