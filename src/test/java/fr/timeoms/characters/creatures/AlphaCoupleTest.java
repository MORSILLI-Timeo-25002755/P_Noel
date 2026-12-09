package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.characters.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AlphaCoupleTest {
    private Pack pack;
    private Lycanthrope fenrir;
    private Lycanthrope luna;

    // nextInt renvoie toujours la valeur fixee (bornee), pour maitriser la taille de la portee
    private static class FixedRandom extends Random {
        private final int fixedInt;

        FixedRandom(int fixedInt) {
            super(42);
            this.fixedInt = fixedInt;
        }

        @Override
        public int nextInt(int bound) {
            return Math.min(fixedInt, bound - 1);
        }
    }

    private static Lycanthrope lycan(String name, Gender gender, int age, int strength, Enclosure den) {
        return new Lycanthrope(name, gender, age, Lycanthrope.DEFAULT_INITIAL_MAGIC, strength, 1.0, den, null);
    }

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        pack = new Pack("Meute du nord", null);
        fenrir = lycan("Fenrir", Gender.MALE, 40, 80, null);
        luna = lycan("Luna", Gender.FEMALE, 35, 70, null);
    }

    @Test
    void coupleNeedsTwoAdultAlphasOfOppositeSex() {
        assertThrows(IllegalArgumentException.class, () -> new AlphaCouple(fenrir, luna));

        pack.createHierarchy(List.of(fenrir, luna));
        AlphaCouple couple = pack.getAlphaCouple();
        assertSame(fenrir, couple.getMale());
        assertSame(luna, couple.getFemale());
        assertThrows(IllegalArgumentException.class, () -> new AlphaCouple(luna, fenrir));
        assertThrows(IllegalArgumentException.class, () -> new AlphaCouple(fenrir, null));
    }

    @Test
    void noReproductionOutsideMatingSeasonOrWithoutCouple() {
        assertTrue(pack.reproduce(true, new Random(1)).isEmpty());

        pack.createHierarchy(List.of(fenrir, luna));
        assertTrue(pack.reproduce(false, new Random(1)).isEmpty());
        assertEquals(2, pack.size());
    }

    @Test
    void firstLitterIsBetaThenNextLitterIsGamma() {
        pack.createHierarchy(List.of(fenrir, luna));

        List<Lycanthrope> first = pack.reproduce(true, new FixedRandom(6));
        assertEquals(AlphaCouple.MAX_LITTER_SIZE, first.size());
        for (Lycanthrope cub : first) {
            assertSame(DominationRank.BETA, cub.getRank());
            assertSame(AgeCategory.YOUNG, cub.getAgeCategory());
            assertSame(pack, cub.getPack());
        }

        List<Lycanthrope> second = pack.reproduce(true, new FixedRandom(0));
        assertEquals(AlphaCouple.MIN_LITTER_SIZE, second.size());
        assertSame(DominationRank.GAMMA, second.get(0).getRank());
        assertEquals(2 + 7 + 1, pack.size());
    }

    @Test
    void litterStopsWhenTheDenIsFull() {
        Enclosure den = new Enclosure("Tanière", 100, 4, true);
        Lycanthrope father = lycan("Akela", Gender.MALE, 30, 80, den);
        Lycanthrope mother = lycan("Raksha", Gender.FEMALE, 30, 70, den);
        pack.createHierarchy(List.of(father, mother));

        List<Lycanthrope> litter = pack.reproduce(true, new FixedRandom(6));

        assertEquals(2, litter.size());
        assertEquals(4, den.numberOfCharacters());
        assertTrue(den.getCharacters().containsAll(litter));
        assertFalse(den.canAccept(lycan("Intrus", Gender.MALE, 30, 50, null)));
    }

    @Test
    void cubsAreCreatedByTheFactoryWithinBounds() {
        Random random = new Random(7);
        for (int i = 1; i <= 20; i++) {
            Lycanthrope cub = CubFactory.createCub(luna, i, random);
            assertEquals(0, cub.getAge());
            assertTrue(cub.getStrength() >= CubFactory.MIN_CUB_STRENGTH);
            assertTrue(cub.getStrength() <= CubFactory.MAX_CUB_STRENGTH);
            assertTrue(cub.isSolitary());
            assertTrue(cub.getName().startsWith("Petit de Luna"));
        }
    }
}
