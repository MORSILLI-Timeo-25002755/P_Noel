package fr.timeoms.santa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;
import fr.timeoms.village.SantaVillage;
import fr.timeoms.village.VillageInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// ce que la carte et le panneau d'inspection affichent, verifie sans lancer JavaFX
class ReportsTest {

    @BeforeEach
    void reset() {
        VillageInitializer.resetSingletons();
    }

    @Test
    void everyBuildingTypeOfTheVillageHasItsOwnFrenchLabel() {
        SantaVillage village = VillageInitializer.createDefaultVillage(new SimulationEventBus());
        Set<String> labels = new HashSet<>();
        for (Building building : village.getBuildings()) {
            String label = BuildingReport.of(building).typeLabel();
            assertFalse(label.equals(building.getClass().getSimpleName()), "libellé manquant pour " + label);
            labels.add(label);
        }
        assertEquals(11, labels.size());
    }

    @Test
    void storageShowsItsStocksAndNeedsNoMaintenance() {
        Storage storage = new Storage("Réserve", 40, 20);
        storage.addFood(Food.BISCUIT, 7);

        BuildingReport report = BuildingReport.of(storage);

        assertTrue(report.isStorage());
        assertEquals(7, report.stocks().get(Food.BISCUIT));
        assertEquals(20, report.maxStockPerFood());
        assertEquals("Sans entretien", report.cleanlinessLabel());
    }

    @Test
    void detailsTellWhoCanEnter() {
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 4, DegreeCleanliness.OK);
        new Elf("Albin", Gender.MALE, 120, chalet, null);
        Enclosure den = new Enclosure("Tanière", 100, 6, true);
        Lycanthrope fenrir = new Lycanthrope("Fenrir", Gender.MALE, 40, den, null);
        Lycanthrope luna = new Lycanthrope("Luna", Gender.FEMALE, 35, den, null);
        Pack pack = new Pack("Meute du nord", null);
        pack.createHierarchy(List.of(fenrir, luna));
        den.setPack(pack);

        assertEquals("Genre : Masculin", BuildingReport.of(chalet).details());
        assertEquals("Correct", BuildingReport.of(chalet).cleanlinessLabel());
        assertEquals("Lycanthrope · Meute du nord", BuildingReport.of(den).details());
    }

    @Test
    void characterBadgesShowTheSpecialRules() {
        Workshop workshop = new Workshop("Atelier", 50, 6);
        VisitorChild lou = new VisitorChild("Lou", Gender.FEMALE, 8, workshop, null);
        Elf holly = new Elf("Holly", Gender.FEMALE, 80, workshop, null);
        holly.transformIntoPrankster(2);
        holly.emitSound();
        Enclosure closed = new Enclosure("Enclos fermé", 50, 4, false);
        LivingSnowman olaf = new LivingSnowman("Olaf", Gender.MALE, 2, closed, null);
        olaf.onTurnElapsed();
        Lycanthrope loki = new Lycanthrope("Loki", Gender.MALE, 28, null, null);

        CharacterReport child = CharacterReport.of(lou);
        assertEquals("Enfant visiteur", child.species());
        assertEquals("Humanoïde", child.kind());
        assertEquals("Atelier", child.location());
        assertTrue(child.badges().contains("Magie x2"));

        List<String> elfBadges = CharacterReport.of(holly).badges();
        assertTrue(elfBadges.contains("Farceur (2 tours)"));
        assertTrue(elfBadges.contains("Bruyant"));

        assertEquals("Créature", CharacterReport.of(olaf).kind());
        assertTrue(CharacterReport.of(olaf).badges().contains("Intérieur 1/" + LivingSnowman.MAX_INDOOR_TURNS));
        assertTrue(CharacterReport.of(loki).badges().contains("Solitaire"));
        assertEquals("-", CharacterReport.of(loki).location());
    }

    @Test
    void clockTowerCardGivesTheTime() {
        assertEquals(ClockTower.getInstance().getFormattedTime(), BuildingReport.of(ClockTower.getInstance()).details());
    }
}
