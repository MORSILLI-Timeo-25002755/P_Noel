package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.characters.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DominationResolverTest {
    private final DominationResolver resolver = new DominationResolver();
    private Pack pack;
    private Lycanthrope fenrir;
    private Lycanthrope luna;

    private static Lycanthrope lycan(String name, Gender gender, int strength, double impetuosity) {
        return new Lycanthrope(name, gender, 30, Lycanthrope.DEFAULT_INITIAL_MAGIC, strength, impetuosity, null, null);
    }

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        pack = new Pack("Meute du nord", null);
        fenrir = lycan("Fenrir", Gender.MALE, 80, 1.0);
        luna = lycan("Luna", Gender.FEMALE, 70, 1.0);
    }

    @Test
    void winnerSwapsRankWithAStrongerRankedTarget() {
        Lycanthrope baloo = lycan("Baloo", Gender.MALE, 50, 1.0);
        Lycanthrope bagheera = lycan("Bagheera", Gender.MALE, 45, 1.5);
        pack.createHierarchy(List.of(fenrir, luna, baloo, bagheera));
        assertSame(DominationRank.BETA, baloo.getRank());
        assertSame(DominationRank.GAMMA, bagheera.getRank());
        for (int i = 0; i < 3; i++) {
            bagheera.increaseDominationFactor();
        }

        assertSame(DominationOutcome.SUCCESS, resolver.attemptDomination(bagheera, baloo));

        assertSame(DominationRank.BETA, bagheera.getRank());
        assertSame(DominationRank.GAMMA, baloo.getRank());
        assertEquals(4, bagheera.getDominationFactor());
        assertEquals(-1, baloo.getDominationFactor());
    }

    @Test
    void beatingTheAlphaMaleFormsANewCouple() {
        Lycanthrope akela = lycan("Akela", Gender.MALE, 78, 1.2);
        pack.createHierarchy(List.of(fenrir, luna, akela));
        akela.increaseDominationFactor();

        assertSame(DominationOutcome.SUCCESS, resolver.attemptDomination(akela, fenrir));

        assertSame(akela, pack.getAlphaMale());
        assertSame(DominationRank.ALPHA, akela.getRank());
        assertSame(DominationRank.BETA, fenrir.getRank());
        assertSame(luna, pack.getAlphaFemale());
        assertTrue(pack.hasAlphaCouple());
    }

    @Test
    void dominatingAnOmegaNeverDemotesTheWinner() {
        Lycanthrope baloo = lycan("Baloo", Gender.MALE, 60, 1.0);
        Lycanthrope weak = lycan("Chetif", Gender.MALE, 20, 1.0);
        pack.createHierarchy(List.of(fenrir, luna, baloo, weak));
        assertSame(DominationRank.OMEGA, weak.getRank());

        assertSame(DominationOutcome.SUCCESS, resolver.attemptDomination(baloo, weak));

        assertSame(DominationRank.BETA, baloo.getRank());
        assertSame(DominationRank.OMEGA, weak.getRank());
    }

    @Test
    void failedChallengeAgainstAlphaMaleMakesADispersalCandidate() {
        Lycanthrope akela = lycan("Akela", Gender.MALE, 78, 1.2);
        pack.createHierarchy(List.of(fenrir, luna, akela));

        assertSame(DominationOutcome.FAILURE, resolver.attemptDomination(akela, fenrir));

        assertEquals(-1, akela.getDominationFactor());
        assertEquals(0, fenrir.getDominationFactor());
        assertTrue(akela.isDispersalCandidate());
        assertSame(fenrir, pack.getAlphaMale());
        // les lycanthropes ne se tuent pas entre eux
        assertTrue(akela.isAlive() && fenrir.isAlive());
    }

    @Test
    void forbiddenAttempts() {
        Lycanthrope raksha = lycan("Raksha", Gender.FEMALE, 60, 2.0);
        Lycanthrope coward = lycan("Mowgli", Gender.MALE, 40, 1.0);
        Lycanthrope loner = lycan("Loki", Gender.MALE, 90, 1.0);
        pack.createHierarchy(List.of(fenrir, luna, raksha, coward));

        assertFalse(resolver.canAttemptDomination(fenrir, luna), "la femelle alpha est intouchable");
        assertFalse(resolver.canAttemptDomination(raksha, fenrir), "seul un male adulte defie le male alpha");
        assertFalse(resolver.canAttemptDomination(coward, fenrir), "trop faible pour oser");
        assertFalse(resolver.canAttemptDomination(loner, coward), "un solitaire n'a pas de meute");
        assertFalse(resolver.canAttemptDomination(fenrir, fenrir));
        assertSame(DominationOutcome.NOT_ALLOWED, resolver.attemptDomination(raksha, luna));
        assertEquals(0, raksha.getDominationFactor());
    }
}
