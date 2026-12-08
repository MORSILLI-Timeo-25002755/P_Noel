package fr.timeoms.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.MagicSchool;
import fr.timeoms.buildings.Playground;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.Prank;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.santa.SantaClaus;
import fr.timeoms.village.SantaVillage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// regles speciales du sujet verifiees a travers le village et le moteur (et pas classe par classe)
class SpecialCharactersTest {
    private SantaVillage village;

    @BeforeEach
    void setUp() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
        SantaClaus.resetInstance();
        village = new SantaVillage(2000, 50, null);
    }

    @Test
    void visitorChildIsEntertainedOnArrivalAndCountsDouble() {
        Playground playground = new Playground("Aire de jeux", 100, 10);
        village.addBuilding(playground);
        VisitorChild child = new VisitorChild("Lou", Gender.FEMALE, 8, 100, null, null);
        village.welcomeCharacter(child, playground);

        // il se divertit des son arrivee (+8), puis sa magie compte double
        assertEquals(100 + 8, child.getChristmasMagic());
        assertEquals(2 * child.getChristmasMagic(), village.getTotalChristmasMagic());
    }

    @Test
    void snowmanSurvivesOutsideButMeltsInside() {
        Enclosure snowEnclosure = new Enclosure("Enclos enneigé", 80, 4, true);
        MagicSchool school = new MagicSchool("École", 60, 6);
        village.addBuilding(snowEnclosure);
        village.addBuilding(school);
        LivingSnowman outside = new LivingSnowman("Flocon", Gender.MALE, 2, snowEnclosure, null);
        LivingSnowman inside = new LivingSnowman("Glaçon", Gender.MALE, 1, school, null);

        for (int i = 0; i <= LivingSnowman.MAX_INDOOR_TURNS; i++) {
            outside.onTurnElapsed();
            inside.onTurnElapsed();
        }

        assertFalse(outside.isMelted());
        assertTrue(inside.isMelted());
        assertEquals(outside.getChristmasMagic(), village.getTotalChristmasMagic());
    }

    @Test
    void prankHelpsIdleHumanoidsAndHurtsCreatures() {
        MagicSchool school = new MagicSchool("École", 60, 6);
        village.addBuilding(school);
        Elf prankster = new Elf("Farceur", Gender.MALE, 100, school, null);
        Elf idle = new Elf("Rêveur", Gender.MALE, 100, school, null);
        Lycanthrope lycan = new Lycanthrope("Loki", Gender.MALE, 28, school, null);
        prankster.transformIntoPrankster();

        assertTrue(prankster.makePrank(Prank.ZIPLINE));

        assertEquals(100 + Prank.ZIPLINE.getHumanoidMagicBonus(), idle.getChristmasMagic());
        assertEquals(Lycanthrope.DEFAULT_INITIAL_MAGIC - Prank.ZIPLINE.getCreatureMagicPenalty(), lycan.getChristmasMagic());
    }

    @Test
    void grimEncounterRemovesVictimAndHurtsWitnesses() {
        MagicSchool school = new MagicSchool("École", 60, 6);
        village.addBuilding(school);
        Lycanthrope lycan = new Lycanthrope("Fenrir", Gender.MALE, 40, school, null);
        Elf victim = new Elf("Albin", Gender.MALE, 100, school, null);
        Elf witness = new Elf("Basile", Gender.MALE, 100, school, null);
        GrimEncounterResolver resolver = new GrimEncounterResolver(null);

        resolver.executeGrimEncounter(school, lycan, victim);

        assertFalse(school.getCharacters().contains(victim));
        assertEquals(100 - GrimEncounterResolver.GRIM_ENCOUNTER_MAGIC_LOSS, witness.getChristmasMagic());
        assertEquals(2, village.getTotalCharacterCount());
    }
}
