package fr.timeoms.buildings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.DominationRank;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.santa.SantaClaus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EnclosurePackTest {
    private Enclosure den;
    private Enclosure woods;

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

    private static Lycanthrope lycan(String name, Gender gender, int age, int strength, Enclosure where) {
        return new Lycanthrope(name, gender, age, Lycanthrope.DEFAULT_INITIAL_MAGIC, strength, 1.0, where, null);
    }

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        SantaClaus.resetInstance();
        den = new Enclosure("Tanière", 100, 6, true);
        woods = new Enclosure("Bois des solitaires", 80, 4, true);
    }

    private Pack packIn(Enclosure enclosure, Lycanthrope... members) {
        Pack pack = new Pack("Meute de " + enclosure.getName(), null);
        pack.createHierarchy(List.of(members));
        enclosure.setPack(pack);
        return pack;
    }

    @Test
    void outcastsDisperseButStayInTheirEnclosure() {
        Lycanthrope fenrir = lycan("Fenrir", Gender.MALE, 40, 90, den);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 80, den);
        Lycanthrope weak = lycan("Chetif", Gender.MALE, 30, 20, den);
        Lycanthrope akela = lycan("Akela", Gender.MALE, 30, 70, den);
        Pack pack = packIn(den, fenrir, luna, weak, akela);
        akela.setDispersalCandidate(true);

        assertTrue(pack.disperseOutcasts(new FixedRandom(0.99)).isEmpty());
        List<Lycanthrope> dispersed = pack.disperseOutcasts(new FixedRandom(0.0));

        assertEquals(List.of(weak, akela), dispersed);
        assertTrue(weak.isSolitary());
        assertNull(weak.getRank());
        assertFalse(akela.isDispersalCandidate());
        assertSame(den, weak.getCurrentBuilding());
        assertEquals(2, pack.size());
    }

    @Test
    void solitaryMaleAndFemaleFoundANewPack() {
        Lycanthrope loki = lycan("Loki", Gender.MALE, 28, 60, woods);
        Lycanthrope selene = lycan("Selene", Gender.FEMALE, 24, 50, woods);
        Lycanthrope cub = lycan("Louveteau", Gender.MALE, 4, 20, woods);
        assertTrue(woods.canFoundNewPack());

        Optional<Pack> founded = woods.foundNewPack("Meute du bois", null);

        assertTrue(founded.isPresent());
        Pack pack = founded.get();
        assertSame(pack, woods.getPack().orElseThrow());
        assertEquals(3, pack.size());
        assertSame(loki, pack.getAlphaMale());
        assertSame(selene, pack.getAlphaFemale());
        assertSame(DominationRank.BETA, cub.getRank());
        assertFalse(woods.canFoundNewPack());
        assertTrue(woods.foundNewPack("Doublon", null).isEmpty());
    }

    @Test
    void noFoundingWithoutAnAdultCoupleOfSolitaries() {
        lycan("Loki", Gender.MALE, 28, 60, woods);
        lycan("Fenris", Gender.MALE, 30, 60, woods);
        assertFalse(woods.canFoundNewPack());

        lycan("Petite", Gender.FEMALE, 5, 30, woods);
        assertFalse(woods.canFoundNewPack(), "la femelle doit etre adulte");
    }

    @Test
    void anEnclosureHoldsOnlyOnePackButAcceptsSolitaries() {
        Lycanthrope fenrir = lycan("Fenrir", Gender.MALE, 40, 90, den);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 80, den);
        packIn(den, fenrir, luna);
        Lycanthrope loki = lycan("Loki", Gender.MALE, 28, 60, woods);
        Lycanthrope selene = lycan("Selene", Gender.FEMALE, 24, 50, woods);
        woods.foundNewPack("Meute du bois", null);

        Enclosure third = new Enclosure("Clairière", 80, 4, true);
        Lycanthrope wanderer = lycan("Vagabond", Gender.MALE, 30, 50, third);
        assertTrue(den.canAccept(wanderer));
        loki.leavePack();
        assertTrue(den.canAccept(loki));
        assertFalse(den.canAccept(selene), "Selene appartient a une autre meute");
    }

    @Test
    void santaMovesASolitaryAloneAndAnEmptiedPackNoLongerCounts() {
        Lycanthrope fenrir = lycan("Fenrir", Gender.MALE, 40, 90, den);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 80, den);
        Pack pack = packIn(den, fenrir, luna);
        SantaClaus santa = SantaClaus.getInstance();

        assertFalse(santa.transferCharacter(fenrir, den, woods).success());
        fenrir.leavePack();
        assertTrue(santa.transferCharacter(fenrir, den, woods).success());
        assertSame(woods, fenrir.getCurrentBuilding());

        luna.leavePack();
        assertTrue(pack.isEmpty());
        assertFalse(den.hasPack());
    }
}
