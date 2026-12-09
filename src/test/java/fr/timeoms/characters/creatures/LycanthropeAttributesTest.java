package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.characters.Gender;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LycanthropeAttributesTest {

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    private static Lycanthrope adult(int strength) {
        return new Lycanthrope("Fenrir", Gender.MALE, 30, Lycanthrope.DEFAULT_INITIAL_MAGIC,
                strength, Lycanthrope.DEFAULT_IMPETUOSITY, null, null);
    }

    @Test
    void greekRanksFollowLexicographicOrderWithOmegaLast() {
        DominationRank[] ranks = DominationRank.values();
        assertSame(DominationRank.ALPHA, ranks[0]);
        assertSame(DominationRank.OMEGA, ranks[ranks.length - 1]);
        for (int i = 0; i < ranks.length - 1; i++) {
            assertTrue(ranks[i].dominates(ranks[i + 1]), ranks[i] + " doit dominer " + ranks[i + 1]);
            assertFalse(ranks[i + 1].dominates(ranks[i]));
        }
        assertTrue(DominationRank.ALPHA.dominates(DominationRank.OMEGA));
        assertFalse(DominationRank.BETA.dominates(DominationRank.BETA));
        assertFalse(DominationRank.ALPHA.dominates(null));
        assertEquals("α", DominationRank.ALPHA.toString());
        assertEquals('ω', DominationRank.OMEGA.getSymbol());
    }

    @Test
    void nextLowerRankNeverFallsIntoOmegaAutomatically() {
        assertSame(DominationRank.BETA, DominationRank.ALPHA.nextLowerRank());
        assertSame(DominationRank.GAMMA, DominationRank.BETA.nextLowerRank());
        assertSame(DominationRank.PSI, DominationRank.PSI.nextLowerRank());
        assertSame(DominationRank.OMEGA, DominationRank.OMEGA.nextLowerRank());
    }

    @Test
    void ageCategoryFollowsAgeUp() {
        Lycanthrope cub = new Lycanthrope("Louveteau", Gender.FEMALE, AgeCategory.ADULT_MIN_AGE - 1, null, null);
        assertSame(AgeCategory.YOUNG, cub.getAgeCategory());
        assertFalse(cub.isAdult());

        cub.ageUp();
        assertSame(AgeCategory.ADULT, cub.getAgeCategory());
        assertTrue(cub.isAdult());

        Lycanthrope elder = new Lycanthrope("Ancien", Gender.MALE, AgeCategory.OLD_MIN_AGE - 1, null, null);
        elder.ageUp();
        assertSame(AgeCategory.OLD, elder.getAgeCategory());
        assertFalse(elder.isAdult());
    }

    @Test
    void solitaryLycanthropeHasNoRank() {
        Lycanthrope lycan = adult(50);
        assertTrue(lycan.isSolitary());
        assertNull(lycan.getRank());
        assertFalse(lycan.leavePack());
        assertThrows(IllegalStateException.class, () -> lycan.setRank(DominationRank.BETA));

        new Pack("Meute", null).addLycanthrope(lycan, DominationRank.GAMMA);
        assertFalse(lycan.isSolitary());
        assertSame(DominationRank.GAMMA, lycan.getRank());
        lycan.setRank(DominationRank.BETA);
        assertSame(DominationRank.BETA, lycan.getRank());
    }

    @Test
    void leavePackMakesLycanthropeSolitaryAndLogsIt() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);
        Lycanthrope lycan = new Lycanthrope("Akela", Gender.MALE, 25, null, bus);
        new Pack("Meute", null).addLycanthrope(lycan, DominationRank.BETA);

        assertTrue(lycan.leavePack());
        assertTrue(lycan.isSolitary());
        assertNull(lycan.getRank());
        assertTrue(events.stream().anyMatch(e -> e.message().contains("quitte sa meute")));
    }

    @Test
    void levelReflectsEveryCharacteristicImmediately() {
        Lycanthrope lycan = new Lycanthrope("Loki", Gender.MALE, AgeCategory.ADULT_MIN_AGE - 1,
                Lycanthrope.DEFAULT_INITIAL_MAGIC, 40, 1.0, null, null);
        int level = lycan.getLevel();
        assertEquals(AgeCategory.YOUNG.getLevelBonus() + 40, level);

        lycan.ageUp();
        assertEquals(level + AgeCategory.ADULT.getLevelBonus() - AgeCategory.YOUNG.getLevelBonus(), lycan.getLevel());
        level = lycan.getLevel();

        lycan.setStrength(45);
        assertEquals(level + 5, lycan.getLevel());
        level = lycan.getLevel();

        lycan.increaseDominationFactor();
        assertEquals(level + Lycanthrope.DOMINATION_LEVEL_WEIGHT, lycan.getLevel());
        lycan.decreaseDominationFactor();
        lycan.decreaseDominationFactor();
        assertEquals(level - Lycanthrope.DOMINATION_LEVEL_WEIGHT, lycan.getLevel());
        assertEquals(-1, lycan.getDominationFactor());
        level = lycan.getLevel();

        new Pack("Meute", null).addLycanthrope(lycan, DominationRank.OMEGA);
        assertEquals(level, lycan.getLevel());
        lycan.setRank(DominationRank.ALPHA);
        assertEquals(level + DominationRank.ALPHA.getLevelBonus(), lycan.getLevel());
        assertTrue(DominationRank.ALPHA.getLevelBonus() > DominationRank.BETA.getLevelBonus());
    }

    @Test
    void levelIsNeverNegative() {
        Lycanthrope lycan = adult(1);
        for (int i = 0; i < 20; i++) {
            lycan.decreaseDominationFactor();
        }
        assertEquals(0, lycan.getLevel());
    }

    @Test
    void invalidStrengthOrImpetuosityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> adult(0));
        assertThrows(IllegalArgumentException.class, () -> adult(10).setStrength(-3));
        assertThrows(IllegalArgumentException.class, () -> new Lycanthrope("Trop calme", Gender.MALE, 30,
                Lycanthrope.DEFAULT_INITIAL_MAGIC, 50, Lycanthrope.MIN_IMPETUOSITY - 0.1, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Lycanthrope("Trop fougueux", Gender.MALE, 30,
                Lycanthrope.DEFAULT_INITIAL_MAGIC, 50, Lycanthrope.MAX_IMPETUOSITY + 0.1, null, null));
        assertFalse(new Pack("Meute", null).addLycanthrope(adult(10), null));
    }

    @Test
    void displayShowsAllCharacteristics() {
        Lycanthrope lycan = adult(60);
        new Pack("Meute", null).addLycanthrope(lycan, DominationRank.ALPHA);
        String display = lycan.toString();
        for (String expected : List.of("Fenrir", "adulte", "strength=60", "dominationFactor=0",
                "rank=α", "level=" + lycan.getLevel(), "impetuosity=1.0")) {
            assertTrue(display.contains(expected), "affichage sans " + expected + " : " + display);
        }
        lycan.leavePack();
        assertTrue(lycan.toString().contains("rank=solitaire"));
    }
}
