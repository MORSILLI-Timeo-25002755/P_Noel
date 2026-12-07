package fr.timeoms.characters.humanoids;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Playground;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.events.SimulationEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PranksterElfTest {

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void allExpectedPranksExistWithFrenchNamesAndPositiveEffects() {
        assertNotNull(Prank.valueOf("MAGIC_MILK"));
        assertNotNull(Prank.valueOf("SOCK_SOUP"));
        assertNotNull(Prank.valueOf("ROLLED_TOILET_PAPER"));
        assertNotNull(Prank.valueOf("GOOGLY_EYES"));
        assertNotNull(Prank.valueOf("ZIPLINE"));

        for (Prank prank : Prank.values()) {
            assertFalse(prank.getDisplayName().isBlank());
            assertEquals(prank.getDisplayName(), prank.toString());
            assertFalse(prank.getDescription().isBlank());
            assertTrue(prank.getHumanoidMagicBonus() > 0);
            assertTrue(prank.getCreatureMagicPenalty() > 0);
        }
    }

    @Test
    void elfTransformsTemporarilyIntoPranksterAndRevertsAutomatically() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);
        Elf elf = new Elf("Farceur", Gender.MALE, 120, playground, bus);

        assertFalse(elf.isPrankster());
        assertEquals(Elf.SPECIES_SOUND, elf.getSound());
        assertFalse(elf.makePrank(Prank.MAGIC_MILK));
        assertThrows(IllegalArgumentException.class, () -> elf.transformIntoPrankster(0));

        elf.transformIntoPrankster(2);
        assertTrue(elf.isPrankster());
        assertEquals(2, elf.getPranksterTurnsRemaining());
        assertEquals(Elf.PRANKSTER_SOUND, elf.getSound());

        elf.onTurnElapsed();
        assertTrue(elf.isPrankster());
        assertEquals(1, elf.getPranksterTurnsRemaining());

        elf.onTurnElapsed();
        assertFalse(elf.isPrankster());
        assertEquals(0, elf.getPranksterTurnsRemaining());
        assertEquals(Elf.SPECIES_SOUND, elf.getSound());
        assertEquals(playground, elf.getCurrentBuilding());
        assertTrue(playground.getCharacters().contains(elf));
    }

    @Test
    void makePrankAffectsNonWorkingHumanoidsWorkingHumanoidsCreaturesAndRestingCharactersProperly() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);

        Elf prankster = new Elf("Farceur", Gender.MALE, 120, 100, playground, bus);
        ChristmasFairy idleFairy = new ChristmasFairy("Fée Libre", Gender.FEMALE, 200, 100, playground, bus);
        ChristmasFairy workingFairy = new ChristmasFairy("Fée Au Travail", Gender.FEMALE, 200, 100, playground, bus);
        VisitorChild sleepingChild = new VisitorChild("Enfant Endormi", Gender.MALE, 8, 100, playground, bus);
        Reindeer reindeer = new Reindeer("Rudolph", Gender.MALE, 10, 100, playground, bus);

        workingFairy.work();
        int workingFairyMagicBefore = workingFairy.getChristmasMagic();
        sleepingChild.rest();
        prankster.transformIntoPrankster();

        assertTrue(prankster.makePrank(Prank.SOCK_SOUP));

        // Humanoïde hors travail : +bonus
        assertEquals(100 + Prank.SOCK_SOUP.getHumanoidMagicBonus(), idleFairy.getChristmasMagic());
        // Humanoïde au travail : aucune augmentation
        assertEquals(workingFairyMagicBefore, workingFairy.getChristmasMagic());
        // Créature : -malus
        assertEquals(100 - Prank.SOCK_SOUP.getCreatureMagicPenalty(), reindeer.getChristmasMagic());
        // Personnage au repos : ne perçoit pas la farce
        assertEquals(100, sleepingChild.getChristmasMagic());
        // Le lutin farceur lui-même : magie inchangée
        assertEquals(100, prankster.getChristmasMagic());

        // Farces en quantité illimitée (répétable sans stock)
        assertTrue(prankster.makePrank(Prank.SOCK_SOUP));
        assertEquals(100 + 2 * Prank.SOCK_SOUP.getHumanoidMagicBonus(), idleFairy.getChristmasMagic());
    }
}
