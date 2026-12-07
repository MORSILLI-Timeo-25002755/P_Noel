package fr.timeoms.characters.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.Playground;
import fr.timeoms.buildings.PostOffice;
import fr.timeoms.buildings.ToyShop;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CreaturesTest {

    @BeforeEach
    void resetClockTower() {
        ClockTower.resetInstance();
    }

    @Test
    void capabilitiesMatrixAndSoundsMatchSpecification() {
        SimulationEventBus bus = new SimulationEventBus();
        Playground playground = new Playground("Aire de jeux", 100, 10);

        Character reindeer = new Reindeer("Rudolph", Gender.MALE, 10, playground, bus);
        Character spirit = new NorthernSpirit("Borée", Gender.FEMALE, 500, playground, bus);
        Character snowman = new LivingSnowman("Olaf", Gender.MALE, 2, playground, bus);
        Character lycan = new Lycanthrope("Fenrir", Gender.MALE, 25, playground, bus);

        assertTrue(reindeer instanceof Creature);
        assertFalse(reindeer instanceof FantasticBeing);
        assertFalse(reindeer instanceof Workable);
        assertFalse(reindeer instanceof Entertainable);
        assertEquals(Reindeer.SPECIES_SOUND, reindeer.emitSound());

        for (Character fantasticCreature : List.of(spirit, snowman, lycan)) {
            assertTrue(fantasticCreature instanceof Creature);
            assertTrue(fantasticCreature instanceof FantasticBeing);
            assertFalse(fantasticCreature instanceof Workable);
            assertFalse(fantasticCreature instanceof Entertainable);
        }

        assertEquals(NorthernSpirit.SPECIES_SOUND, spirit.emitSound());
        assertEquals(LivingSnowman.SPECIES_SOUND, snowman.emitSound());
        assertEquals(Lycanthrope.SPECIES_SOUND, lycan.makeSound());
        assertTrue(lycan.isNoisy());
    }

    @Test
    void livingSnowmanSurvivesOutdoorsAndResetsIndoorCounter() {
        SimulationEventBus bus = new SimulationEventBus();
        Enclosure closedEnclosure = new Enclosure("Enclos fermé", 60, 5, false);
        Enclosure openEnclosure = new Enclosure("Enclos ouvert", 60, 5, true);

        LivingSnowman snowman = new LivingSnowman("Flocon", Gender.MALE, 1, 90, closedEnclosure, bus);

        for (int i = 0; i < LivingSnowman.MAX_INDOOR_TURNS; i++) {
            assertTrue(snowman.onTurnElapsed());
        }
        assertEquals(LivingSnowman.MAX_INDOOR_TURNS, snowman.getIndoorTurns());
        assertFalse(snowman.isMelted());

        assertTrue(snowman.moveTo(openEnclosure));
        assertEquals(0, snowman.getIndoorTurns());
        assertTrue(snowman.onTurnElapsed());
        assertEquals(0, snowman.getIndoorTurns());
        assertTrue(snowman.isAlive());
    }

    @Test
    void livingSnowmanMeltsAfterExceedingMaxIndoorTurns() {
        SimulationEventBus bus = new SimulationEventBus();
        List<SimulationEvent> events = new ArrayList<>();
        bus.subscribe(events::add);

        Enclosure closedEnclosure = new Enclosure("Enclos fermé", 60, 5, false);
        Enclosure openEnclosure = new Enclosure("Enclos ouvert", 60, 5, true);
        LivingSnowman snowman = new LivingSnowman("Flocon", Gender.MALE, 1, 90, closedEnclosure, bus);

        for (int i = 0; i < LivingSnowman.MAX_INDOOR_TURNS; i++) {
            assertTrue(snowman.onTurnElapsed());
        }
        assertFalse(snowman.onTurnElapsed(), "Le bonhomme doit fondre au-delà de MAX_INDOOR_TURNS");
        assertTrue(snowman.isMelted());
        assertFalse(snowman.isAlive());
        assertNull(snowman.getCurrentBuilding());
        assertFalse(closedEnclosure.getCharacters().contains(snowman));
        assertEquals(0, snowman.getChristmasMagic());
        assertEquals(0, ClockTower.getTotal());
        assertEquals(EventType.WARNING, events.getLast().type());

        assertFalse(snowman.moveTo(openEnclosure));
        assertFalse(snowman.eat(Food.BISCUIT));
        assertFalse(snowman.behaveAsFantasticBeing());
    }

    @Test
    void lycanthropeCanAccessHumanoidBuildingsOnlyWhenAuthorizedOrHumanForm() {
        SimulationEventBus bus = new SimulationEventBus();
        Enclosure enclosure = new Enclosure("Enclos loups", 100, 10, true);
        Workshop workshop = new Workshop("Atelier", 80, 10);
        PostOffice postOffice = new PostOffice("Poste", 60, 10);
        ToyShop toyShop = new ToyShop("Boutique", 60, 10);

        Lycanthrope lycan = new Lycanthrope("Fenrir", Gender.MALE, 25, enclosure, bus);

        assertFalse(lycan.canAccessHumanoidBuildings());
        assertFalse(lycan.moveTo(workshop));
        assertFalse(lycan.moveTo(postOffice));
        assertFalse(lycan.moveTo(toyShop));

        lycan.transformToHuman();
        assertTrue(lycan.isHumanForm());
        assertTrue(lycan.canAccessHumanoidBuildings());
        assertTrue(lycan.moveTo(workshop));
        assertTrue(lycan.moveTo(postOffice));
        assertTrue(lycan.moveTo(toyShop));

        lycan.transformToLycanthrope();
        assertFalse(lycan.canAccessHumanoidBuildings());
        assertFalse(lycan.moveTo(workshop));
    }

    @Test
    void lycanthropeCanHearHowlOnlyWhenAliveAndNotResting() {
        SimulationEventBus bus = new SimulationEventBus();
        Enclosure enclosure = new Enclosure("Enclos loups", 100, 10, true);

        Lycanthrope alpha = new Lycanthrope("Alpha", Gender.MALE, 30, enclosure, bus);
        Lycanthrope beta = new Lycanthrope("Beta", Gender.FEMALE, 22, enclosure, bus);

        String howl = alpha.howl("Appel de la meute !");
        assertTrue(alpha.isNoisy());
        assertTrue(beta.canHearHowl());
        assertTrue(beta.hearHowl(alpha, howl));
        assertFalse(alpha.hearHowl(alpha, howl), "Un lycanthrope ne répond pas à son propre hurlement");

        beta.rest();
        assertFalse(beta.canHearHowl());
        assertFalse(beta.hearHowl(alpha, howl));

        beta.activate();
        beta.setAlive(false);
        assertFalse(beta.canHearHowl());
        assertFalse(beta.hearHowl(alpha, howl));
    }
}
