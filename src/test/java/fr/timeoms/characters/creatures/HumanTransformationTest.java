package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HumanTransformationTest {
    private Enclosure den;
    private Pack pack;
    private Lycanthrope fenrir;
    private Lycanthrope luna;
    private Lycanthrope akela;
    private Lycanthrope raksha;

    private static class FixedRandom extends Random {
        private final double fixedDouble;

        FixedRandom(double fixedDouble) {
            this.fixedDouble = fixedDouble;
        }

        @Override
        public double nextDouble() {
            return fixedDouble;
        }
    }

    private Lycanthrope lycan(String name, Gender gender, int strength) {
        return new Lycanthrope(name, gender, 30, Lycanthrope.DEFAULT_INITIAL_MAGIC, strength, 1.0, den, null);
    }

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        den = new Enclosure("Tanière", 100, 6, true);
        fenrir = lycan("Fenrir", Gender.MALE, 80);
        luna = lycan("Luna", Gender.FEMALE, 70);
        akela = lycan("Akela", Gender.MALE, 60);
        raksha = lycan("Raksha", Gender.FEMALE, 55);
        pack = new Pack("Meute", null);
        pack.createHierarchy(List.of(fenrir, luna, akela, raksha));
        den.setPack(pack);
    }

    @Test
    void failedDepartureKeepsAHumanFormThatOpensHumanoidBuildings() {
        assertFalse(akela.transformIntoHuman(new FixedRandom(0.99)));

        assertTrue(akela.isAlive());
        assertTrue(akela.isHumanForm());
        assertSame(pack, akela.getPack());
        assertTrue(new Workshop("Atelier", 50, 5).canAccept(akela));
    }

    @Test
    void alphaMaleLeavingIsReplacedByTheStrongestAdultMale() {
        assertTrue(fenrir.transformIntoHuman(new FixedRandom(0.0)));

        assertFalse(fenrir.isAlive());
        assertTrue(fenrir.isSolitary());
        assertNull(fenrir.getCurrentBuilding());
        assertFalse(den.getCharacters().contains(fenrir));
        assertSame(akela, pack.getAlphaMale());
        assertSame(DominationRank.ALPHA, akela.getRank());
        assertTrue(pack.hasAlphaCouple());
        assertEquals(1, pack.countAt(DominationRank.ALPHA, Gender.FEMALE));
        assertEquals(3, pack.size());
    }

    @Test
    void alphaFemaleLeavingIsReplacedByTheBestRemainingFemale() {
        assertTrue(luna.transformIntoHuman(new FixedRandom(0.0)));

        assertSame(fenrir, pack.getAlphaMale());
        assertSame(raksha, pack.getAlphaFemale());
        assertSame(DominationRank.ALPHA, raksha.getRank());
        assertSame(raksha, pack.getAlphaCouple().getFemale());
    }

    @Test
    void packWithoutPossibleCoupleDissolvesIntoSolitaries() {
        raksha.transformIntoHuman(new FixedRandom(0.0));
        assertTrue(luna.transformIntoHuman(new FixedRandom(0.0)));

        assertTrue(pack.isEmpty());
        assertNull(pack.getAlphaMale());
        assertFalse(pack.hasAlphaCouple());
        assertTrue(fenrir.isSolitary());
        assertTrue(akela.isSolitary());
        assertFalse(den.hasPack());
    }

    @Test
    void higherLevelMeansBetterChanceToLeave() {
        assertTrue(fenrir.getDepartureProbability() > akela.getDepartureProbability());
        assertTrue(fenrir.getDepartureProbability() <= Lycanthrope.MAX_DEPARTURE_PROBABILITY);

        fenrir.setAlive(false);
        assertFalse(fenrir.transformIntoHuman(new FixedRandom(0.0)));
    }
}
