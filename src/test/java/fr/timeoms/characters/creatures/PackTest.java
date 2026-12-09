package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.characters.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PackTest {
    private Pack pack;

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        pack = new Pack("Meute du nord", null);
    }

    private static Lycanthrope lycan(String name, Gender gender, int age, int strength) {
        return new Lycanthrope(name, gender, age, Lycanthrope.DEFAULT_INITIAL_MAGIC, strength, 1.0, null, null);
    }

    @Test
    void indexesAreUpdatedOnAddRemoveAndChanges() {
        Lycanthrope a = lycan("Akela", Gender.MALE, 30, 60);
        Lycanthrope b = lycan("Bagheera", Gender.MALE, 30, 40);

        assertTrue(pack.addLycanthrope(a, DominationRank.BETA));
        assertTrue(pack.addLycanthrope(b, DominationRank.BETA));
        assertFalse(pack.addLycanthrope(a, DominationRank.GAMMA));
        assertEquals(2, pack.countAt(DominationRank.BETA, Gender.MALE));
        assertEquals(50.0, pack.getAverageStrength());

        b.setRank(DominationRank.GAMMA);
        a.setStrength(80);
        assertEquals(1, pack.countAt(DominationRank.BETA, Gender.MALE));
        assertTrue(pack.hasRank(DominationRank.GAMMA));
        assertEquals(60.0, pack.getAverageStrength());

        assertTrue(b.leavePack());
        assertTrue(b.isSolitary());
        assertNull(b.getRank());
        assertFalse(pack.hasRank(DominationRank.GAMMA));
        assertEquals(80.0, pack.getAverageStrength());
        assertFalse(pack.removeLycanthrope(b));
    }

    @Test
    void createHierarchyElectsStrongestAdultsAndRanksTheOthers() {
        Lycanthrope fenrir = lycan("Fenrir", Gender.MALE, 40, 80);
        Lycanthrope akela = lycan("Akela", Gender.MALE, 25, 60);
        Lycanthrope cub = lycan("Louveteau", Gender.MALE, 5, 90);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 70);
        Lycanthrope selene = lycan("Selene", Gender.FEMALE, 30, 65);

        pack.createHierarchy(List.of(fenrir, akela, cub, luna, selene));

        // le louveteau est plus fort mais pas adulte, il ne peut pas etre alpha
        assertSame(fenrir, pack.getAlphaMale());
        assertSame(luna, pack.getAlphaFemale());
        assertTrue(pack.hasAlphaCouple());
        assertSame(DominationRank.ALPHA, fenrir.getRank());
        assertSame(DominationRank.BETA, cub.getRank());
        assertSame(DominationRank.GAMMA, akela.getRank());
        assertSame(DominationRank.BETA, selene.getRank());
        assertSame(fenrir, pack.getMembersByRank().get(0));
    }

    @Test
    void weakAdultsAreDeclaredOmega() {
        Lycanthrope fenrir = lycan("Fenrir", Gender.MALE, 40, 90);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 80);
        Lycanthrope weak = lycan("Chetif", Gender.MALE, 30, 20);
        Lycanthrope weakCub = lycan("Petit", Gender.MALE, 3, 10);

        pack.createHierarchy(List.of(fenrir, luna, weak, weakCub));

        assertSame(DominationRank.OMEGA, weak.getRank());
        assertTrue(weakCub.getRank() != DominationRank.OMEGA);
        assertTrue(pack.declareOmegas().isEmpty());
    }

    @Test
    void lastOfItsGenderNeverLosesItsRankNaturally() {
        Lycanthrope beta1 = lycan("Baloo", Gender.MALE, 30, 50);
        Lycanthrope beta2 = lycan("Bagheera", Gender.MALE, 30, 50);
        Lycanthrope betaFemale = lycan("Raksha", Gender.FEMALE, 30, 50);
        pack.addLycanthrope(beta1, DominationRank.BETA);
        pack.addLycanthrope(beta2, DominationRank.BETA);
        pack.addLycanthrope(betaFemale, DominationRank.BETA);
        for (Lycanthrope l : List.of(beta1, beta2, betaFemale)) {
            for (int i = 0; i < 5; i++) {
                l.decreaseDominationFactor();
            }
        }

        List<Lycanthrope> demoted = pack.decreaseRanksNaturally();

        assertEquals(1, demoted.size());
        assertEquals(1, pack.countAt(DominationRank.BETA, Gender.MALE));
        assertEquals(1, pack.countAt(DominationRank.GAMMA, Gender.MALE));
        assertSame(DominationRank.BETA, betaFemale.getRank());
    }

    @Test
    void newAlphaMaleRebuildsCoupleWithBestLevelFemale() {
        Lycanthrope fenrir = lycan("Fenrir", Gender.MALE, 40, 80);
        Lycanthrope akela = lycan("Akela", Gender.MALE, 30, 75);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 70);
        Lycanthrope raksha = lycan("Raksha", Gender.FEMALE, 30, 60);
        pack.createHierarchy(List.of(fenrir, akela, luna, raksha));
        for (int i = 0; i < 10; i++) {
            raksha.increaseDominationFactor();
        }

        assertTrue(pack.constituteAlphaCouple(akela));

        assertSame(akela, pack.getAlphaMale());
        assertSame(DominationRank.BETA, fenrir.getRank());
        // l'ancienne femelle prend le rang de son ex conjoint, raksha a desormais le meilleur niveau
        assertSame(DominationRank.BETA, luna.getRank());
        assertSame(raksha, pack.getAlphaFemale());
        assertSame(DominationRank.ALPHA, raksha.getRank());
        assertEquals(2, pack.countAt(DominationRank.ALPHA, Gender.MALE) + pack.countAt(DominationRank.ALPHA, Gender.FEMALE));
    }

    @Test
    void onlyAdultMaleMembersCanBecomeAlphaMale() {
        Lycanthrope cub = lycan("Louveteau", Gender.MALE, 5, 50);
        Lycanthrope luna = lycan("Luna", Gender.FEMALE, 35, 70);
        Lycanthrope outsider = lycan("Loki", Gender.MALE, 30, 70);
        pack.addLycanthrope(cub, DominationRank.BETA);
        pack.addLycanthrope(luna, DominationRank.BETA);

        assertFalse(pack.constituteAlphaCouple(cub));
        assertFalse(pack.constituteAlphaCouple(luna));
        assertFalse(pack.constituteAlphaCouple(outsider));
        assertNull(pack.getAlphaMale());
    }
}
