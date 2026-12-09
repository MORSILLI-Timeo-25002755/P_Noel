package fr.timeoms.colony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import fr.timeoms.buildings.Enclosure;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.DominationRank;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.simulation.SimulationEngine;
import fr.timeoms.village.SantaVillage;
import fr.timeoms.village.VillageInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LycanthropeColonyTest {
    private SantaVillage village;
    private LycanthropeColony colony;
    private Enclosure woods;
    private Lycanthrope loki;
    private Lycanthrope selene;

    // 0.0 declenche tous les evenements aleatoires, 0.99 aucun
    private static class FixedRandom extends Random {
        private final double fixedDouble;

        FixedRandom(double fixedDouble) {
            super(42);
            this.fixedDouble = fixedDouble;
        }

        @Override
        public double nextDouble() {
            return fixedDouble;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }

    @BeforeEach
    void setUp() {
        VillageInitializer.resetSingletons();
        village = new SantaVillage(1000, 40, new SimulationEventBus());
        woods = new Enclosure("Bois des solitaires", 80, 6, true);
        village.addBuilding(woods);
        loki = new Lycanthrope("Loki", Gender.MALE, 28, 100, 60, 1.0, woods, null);
        selene = new Lycanthrope("Selene", Gender.FEMALE, 24, 100, 50, 1.0, woods, null);
        colony = village.getLycanthropeColony();
    }

    @Test
    void solitaryCoupleFoundsAPackAndEveryoneIsHeardByTheMediator() {
        assertTrue(colony.getPacks().isEmpty());
        assertEquals(2, colony.getSolitaries().size());

        colony.advanceColonyTurn(false, new FixedRandom(0.99));

        assertEquals(1, colony.getPacks().size());
        Pack pack = colony.getPacks().get(0);
        assertSame(loki, pack.getAlphaMale());
        assertSame(selene, pack.getAlphaFemale());
        assertTrue(colony.getSolitaries().isEmpty());
        assertTrue(colony.getHowlMediator().getLycanthropes().containsAll(woods.getCharacters()));
    }

    @Test
    void onlyOneLitterPerMatingSeason() {
        colony.advanceColonyTurn(false, new FixedRandom(0.99));
        colony.advanceColonyTurn(true, new FixedRandom(0.99));
        int afterFirstLitter = woods.numberOfCharacters();
        assertEquals(3, afterFirstLitter);

        colony.advanceColonyTurn(true, new FixedRandom(0.99));
        assertEquals(afterFirstLitter, woods.numberOfCharacters());

        colony.advanceColonyTurn(false, new FixedRandom(0.99));
        colony.advanceColonyTurn(true, new FixedRandom(0.99));
        assertEquals(4, woods.numberOfCharacters());
        assertTrue(colony.getHowlMediator().getLycanthropes().containsAll(woods.getCharacters()));
    }

    @Test
    void cubsNeverExceedTheVillageCapacity() {
        SantaVillage smallVillage = new SantaVillage(1000, 3, new SimulationEventBus());
        Enclosure den = new Enclosure("Tanière", 80, 6, true);
        smallVillage.addBuilding(den);
        new Lycanthrope("Akela", Gender.MALE, 28, 100, 60, 1.0, den, null);
        new Lycanthrope("Raksha", Gender.FEMALE, 24, 100, 50, 1.0, den, null);
        LycanthropeColony smallColony = smallVillage.getLycanthropeColony();

        smallColony.advanceColonyTurn(false, new FixedRandom(0.99));
        smallColony.advanceColonyTurn(true, new FixedRandom(0.99));

        assertEquals(3, smallVillage.getTotalCharacterCount());
    }

    @Test
    void humanFormOnlyLastsOneTurn() {
        loki.transformToHuman();
        assertTrue(loki.isHumanForm());

        colony.advanceColonyTurn(false, new FixedRandom(0.99));

        assertFalse(loki.isHumanForm());
    }

    @Test
    void stormyTurnWithEveryEventStaysConsistent() {
        colony.advanceColonyTurn(false, new FixedRandom(0.99));
        int ageBefore = loki.getAge();

        colony.advanceColonyTurn(true, new FixedRandom(0.0));

        // tout le monde a vieilli, hurle et tente de partir : plus aucun couple fantome
        assertTrue(loki.getAge() > ageBefore || !loki.isAlive());
        for (Pack pack : colony.getPacks()) {
            if (pack.hasAlphaCouple()) {
                assertSame(DominationRank.ALPHA, pack.getAlphaMale().getRank());
                assertSame(DominationRank.ALPHA, pack.getAlphaFemale().getRank());
            }
        }
        for (Lycanthrope lycan : colony.getAllLycanthropes()) {
            assertTrue(lycan.isAlive());
        }
    }

    @Test
    void engineAdvancesTheColonyEveryTurn() {
        SantaVillage defaultVillage = VillageInitializer.createDefaultVillage(new SimulationEventBus());
        SimulationEngine engine = new SimulationEngine(defaultVillage, new Random(3));
        LycanthropeColony defaultColony = defaultVillage.getLycanthropeColony();
        assertEquals(1, defaultColony.getPacks().size());

        for (int i = 0; i < 30; i++) {
            engine.nextTurn();
        }

        // les deux solitaires du bois ont fonde leur meute des le premier tour
        assertTrue(defaultColony.getPacks().size() >= 1);
        assertFalse(defaultColony.getHowlMediator().getRecentHowls().isEmpty());
        assertFalse(defaultColony.describe().isBlank());
    }

    @Test
    void packsAreRankedFromStrongestToWeakest() {
        Enclosure den = new Enclosure("Tanière du nord", 80, 6, true);
        village.addBuilding(den);
        new Lycanthrope("Fenrir", Gender.MALE, 30, 100, 90, 1.0, den, null);
        new Lycanthrope("Hati", Gender.FEMALE, 26, 100, 80, 1.0, den, null);
        colony.advanceColonyTurn(false, new FixedRandom(0.99));

        List<Pack> ranking = colony.getPacksByStrength();
        assertEquals(2, ranking.size());
        assertTrue(ranking.get(0).getTotalStrength() >= ranking.get(1).getTotalStrength());
    }

    @Test
    void packReportDescribesTheAlphaCoupleAndItsEnclosure() {
        colony.advanceColonyTurn(false, new FixedRandom(0.99));

        List<PackReport> reports = colony.getPackReports();
        assertEquals(1, reports.size());
        PackReport report = reports.get(0);
        assertEquals("Bois des solitaires", report.enclosure());
        assertEquals(2, report.size());
        assertTrue(report.alphaMale().startsWith("Loki"));
        assertTrue(report.alphaFemale().startsWith("Selene"));
        assertEquals("-", PackReport.describeAlpha(null));
    }
}
