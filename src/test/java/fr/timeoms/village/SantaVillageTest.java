package fr.timeoms.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.santa.SantaClaus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SantaVillageTest {

    @BeforeEach
    void resetSingletons() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
        SantaClaus.resetInstance();
    }

    @Test
    void villageNeedsPositiveAreaAndCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new SantaVillage(0, 10, null));
        assertThrows(IllegalArgumentException.class, () -> new SantaVillage(100, 0, null));
    }

    @Test
    void villageHasTheUniqueSantaClaus() {
        SantaVillage village = new SantaVillage(500, 10, null);
        assertSame(SantaClaus.getInstance(), village.getSantaClaus());
    }

    @Test
    void cannotExceedMaxArea() {
        SantaVillage village = new SantaVillage(100, 10, null);

        assertTrue(village.addBuilding(new Workshop("Atelier", 60, 5)));
        assertFalse(village.addBuilding(new Workshop("Atelier 2", 60, 5)));
        assertEquals(60, village.getUsedArea());
        assertEquals(40, village.getRemainingArea());
    }

    @Test
    void santaHouseAndClockTowerAreUnique() {
        SantaVillage village = new SantaVillage(1000, 10, null);

        assertTrue(village.addBuilding(SantaHouse.getInstance()));
        assertTrue(village.addBuilding(ClockTower.getInstance()));
        assertFalse(village.addBuilding(SantaHouse.getInstance()));
        assertFalse(village.addBuilding(ClockTower.getInstance()));
        assertTrue(village.getClockTower().isPresent());
    }

    @Test
    void cannotWelcomeMoreCharactersThanMaxCapacity() {
        SantaVillage village = new SantaVillage(500, 2, null);
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 10);
        village.addBuilding(chalet);

        assertTrue(village.welcomeCharacter(new Elf("Albin", Gender.MALE, 120, null, null), chalet));
        assertTrue(village.welcomeCharacter(new Elf("Basile", Gender.MALE, 110, null, null), chalet));
        assertFalse(village.welcomeCharacter(new Elf("Cyprien", Gender.MALE, 100, null, null), chalet));
        assertEquals(2, village.getTotalCharacterCount());
    }

    @Test
    void cannotWelcomeIntoBuildingOutsideTheVillage() {
        SantaVillage village = new SantaVillage(500, 5, null);
        Workshop outside = new Workshop("Atelier fantôme", 50, 5);

        Elf elf = new Elf("Albin", Gender.MALE, 120, null, null);
        assertFalse(village.welcomeCharacter(elf, outside));
        assertNull(elf.getCurrentBuilding());
    }

    @Test
    void exposesCharactersOfAllBuildingsAndStorages() {
        SantaVillage village = new SantaVillage(500, 10, null);
        Workshop workshop = new Workshop("Atelier", 50, 5);
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 4);
        Storage storage = new Storage("Réserve");
        village.addBuilding(workshop);
        village.addBuilding(chalet);
        village.addBuilding(storage);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);
        VisitorChild child = new VisitorChild("Lou", Gender.FEMALE, 8, chalet, null);

        List<Character> all = village.getAllCharacters();
        Map<Building, List<Character>> byBuilding = village.getCharactersByBuilding();

        assertEquals(2, all.size());
        assertTrue(all.contains(elf) && all.contains(child));
        assertEquals(List.of(elf), byBuilding.get(workshop));
        assertEquals(List.of(storage), village.getStorages());
        assertEquals(elf.getChristmasMagic() + child.getEffectiveChristmasMagic(), village.getTotalChristmasMagic());
    }

    @Test
    void placeBuildingThrowsTheRefusalReason() throws VillageRuleException {
        SantaVillage village = new SantaVillage(100, 10, null);
        village.placeBuilding(new Workshop("Atelier", 80, 5));
        VillageRuleException refused = assertThrows(VillageRuleException.class,
                () -> village.placeBuilding(new Workshop("Atelier 2", 30, 5)));
        assertTrue(refused.getMessage().contains("Superficie"));
        assertFalse(village.addBuilding(new Workshop("Atelier 3", 30, 5)));
    }

    @Test
    void placeCharacterThrowsWhenVillageIsFull() throws VillageRuleException {
        SantaVillage village = new SantaVillage(500, 1, null);
        Workshop workshop = new Workshop("Atelier", 50, 5);
        village.placeBuilding(workshop);
        village.placeCharacter(new Elf("Pip", Gender.MALE, 120, null, null), workshop);
        assertThrows(VillageRuleException.class,
                () -> village.placeCharacter(new Elf("Pop", Gender.FEMALE, 90, null, null), workshop));
        assertEquals(1, village.getTotalCharacterCount());
    }
}
