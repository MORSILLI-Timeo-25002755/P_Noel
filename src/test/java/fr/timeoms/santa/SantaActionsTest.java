package fr.timeoms.santa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.simulation.GameRules;
import fr.timeoms.simulation.GameState;
import fr.timeoms.simulation.SimulationEngine;
import fr.timeoms.simulation.SimulationPhase;
import fr.timeoms.village.SantaVillage;
import fr.timeoms.village.VillageInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// les boutons JavaFX ne font que lire ces raisons : si elles sont justes, les boutons le sont aussi
class SantaActionsTest {
    private SantaClaus santa;

    @BeforeEach
    void reset() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
        SantaClaus.resetInstance();
        santa = SantaClaus.getInstance();
    }

    @Test
    void maintenanceButtonIsOnlyEnabledForADirtyEmptyBuilding() {
        Workshop workshop = new Workshop("Atelier", 50, 4, DegreeCleanliness.BAD);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);

        assertTrue(santa.getMaintenanceRefusal(workshop).contains("vide"));
        assertTrue(santa.getMaintenanceRefusal(new Storage("Réserve")).contains("entretien"));
        assertTrue(santa.getMaintenanceRefusal(new Workshop("Propre", 50, 4)).contains("propre"));

        elf.moveTo(new Workshop("Autre", 50, 4));
        assertNull(santa.getMaintenanceRefusal(workshop));
        assertTrue(santa.requestMaintenance(workshop).success());
        assertSame(DegreeCleanliness.GOOD, workshop.getIndicator());
    }

    @Test
    void everyTransferRefusalExplainsWhy() {
        Workshop workshop = new Workshop("Atelier", 50, 1);
        Elf albin = new Elf("Albin", Gender.MALE, 120, workshop, null);
        Workshop fullWorkshop = new Workshop("Atelier plein", 50, 1);
        new Elf("Basile", Gender.MALE, 95, fullWorkshop, null);
        DormitoryChalet fairies = new DormitoryChalet("Chalet des fées", 60, 4);
        new Elf("Holly", Gender.FEMALE, 80, fairies, null);
        Enclosure reindeers = new Enclosure("Enclos des rennes", 80, 4, true);
        Reindeer tornade = new Reindeer("Tornade", Gender.FEMALE, 6, reindeers, null);
        Enclosure den = new Enclosure("Tanière", 80, 4, true);
        Lycanthrope fenrir = new Lycanthrope("Fenrir", Gender.MALE, 40, den, null);
        Lycanthrope luna = new Lycanthrope("Luna", Gender.FEMALE, 35, den, null);
        new Pack("Meute", null).createHierarchy(List.of(fenrir, luna));

        assertEquals("Capacité atteinte", santa.getTransferRefusal(albin, workshop, fullWorkshop));
        assertTrue(santa.getTransferRefusal(albin, workshop, fairies).contains("non mixte"));
        assertTrue(santa.getTransferRefusal(albin, workshop, reindeers).contains("créatures"));
        assertTrue(santa.getTransferRefusal(tornade, reindeers, new Workshop("Atelier vide", 50, 4)).contains("interdit aux créatures"));
        assertTrue(santa.getTransferRefusal(tornade, reindeers, den).contains("autre espèce"));
        assertTrue(santa.getTransferRefusal(fenrir, den, reindeers).contains("meute"));
        assertTrue(santa.getTransferRefusal(albin, workshop, workshop).contains("déjà"));
        assertNull(santa.getTransferRefusal(albin, workshop, new Workshop("Libre", 50, 4)));
    }

    @Test
    void refusedOrCancelledTransferNeverCostsAnAction() {
        Workshop workshop = new Workshop("Atelier", 50, 4);
        Elf albin = new Elf("Albin", Gender.MALE, 120, workshop, null);
        Enclosure enclosure = new Enclosure("Enclos", 80, 4, true);

        assertFalse(santa.transferCharacter(albin, workshop, enclosure).success());
        assertEquals(santa.getMaxActionsPerTurn(), santa.getRemainingActions());

        santa.setMaxActionsPerTurn(1);
        santa.startNewTurn();
        assertTrue(santa.transferCharacter(albin, workshop, new Workshop("Libre", 50, 4)).success());
        assertEquals(SantaClaus.NO_ACTION_LEFT_MESSAGE, santa.getTransferRefusal(albin, albin.getCurrentBuilding(), workshop));
        assertEquals(SantaClaus.NO_ACTION_LEFT_MESSAGE, santa.getMaintenanceRefusal(workshop));
    }

    @Test
    void aSantaActionCanEndTheGame() {
        SantaVillage village = VillageInitializer.createDefaultVillage(new SimulationEventBus());
        int magic = village.getTotalChristmasMagic();
        SimulationEngine engine = new SimulationEngine(village, new GameRules(magic + 1, magic - 500, 4), new Random(1));
        Elf elf = village.getBuildingsOfType(Workshop.class).get(0).getCharacters().stream()
                .filter(Elf.class::isInstance).map(Elf.class::cast).findFirst().orElseThrow();

        engine.afterPlayerAction();
        assertFalse(engine.isGameOver());

        elf.increaseMagic(10);
        engine.afterPlayerAction();
        assertSame(GameState.VICTORY_SANTA_TOUR, engine.getGameState());
        assertSame(SimulationPhase.GAME_OVER, engine.getPhase());
    }

    @Test
    void journalFilterLabelsAreReadable() {
        Set<String> labels = new HashSet<>();
        for (EventType type : EventType.values()) {
            labels.add(type.getDisplayName());
        }
        assertEquals(EventType.values().length, labels.size());
        assertEquals("Hurlement", EventType.HOWL.getDisplayName());
    }
}
