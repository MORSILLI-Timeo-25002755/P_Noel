package fr.timeoms.buildings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.PostalElf;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.foods.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AutomaticActivitiesTest {

    @BeforeEach
    void resetSingletons() {
        ClockTower.resetInstance();
        SantaHouse.resetInstance();
    }

    @Test
    void workshopMakesElvesWorkButNotPostalElves() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);
        PostalElf postalElf = new PostalElf("Paco", Gender.MALE, 90, workshop, null);
        int elfMagic = elf.getChristmasMagic();
        int postalMagic = postalElf.getChristmasMagic();

        workshop.performAutomaticActivities();

        assertEquals(elfMagic + Workable.WORK_MAGIC_GAIN, elf.getChristmasMagic());
        assertTrue(elf.isWorking());
        assertEquals(postalMagic, postalElf.getChristmasMagic());
    }

    @Test
    void okCleanlinessHalvesTheGainAndBadBlocksIt() {
        Workshop workshop = new Workshop("Atelier", 50, 5, DegreeCleanliness.OK);
        Elf elf = new Elf("Albin", Gender.MALE, 120, workshop, null);
        int before = elf.getChristmasMagic();

        workshop.performAutomaticActivities();
        assertEquals(before + Workable.WORK_MAGIC_GAIN / 2, elf.getChristmasMagic());

        workshop.setIndicator(DegreeCleanliness.BAD);
        int afterOk = elf.getChristmasMagic();
        workshop.performAutomaticActivities();
        assertEquals(afterOk, elf.getChristmasMagic());
    }

    @Test
    void playgroundGivesBothActivitiesToAnElf() {
        Playground playground = new Playground("Aire de jeux", 100, 10);
        Elf elf = new Elf("Albin", Gender.MALE, 120, playground, null);
        int before = elf.getChristmasMagic();

        playground.performAutomaticActivities();

        int expected = Entertainable.ENTERTAIN_MAGIC_GAIN + FantasticBeing.FANTASTIC_MAGIC_GAIN;
        assertEquals(before + expected, elf.getChristmasMagic());
    }

    @Test
    void visitorChildIsEntertainedEvenInAWorkshop() {
        Workshop workshop = new Workshop("Atelier", 50, 5);
        VisitorChild child = new VisitorChild("Lou", Gender.FEMALE, 8, workshop, null);
        int before = child.getChristmasMagic();

        workshop.performAutomaticActivities();

        assertEquals(before + Entertainable.ENTERTAIN_MAGIC_GAIN, child.getChristmasMagic());
    }

    @Test
    void visitorChildIsNotEntertainedTwiceInToyShop() {
        ToyShop shop = new ToyShop("Boutique", 40, 5);
        VisitorChild child = new VisitorChild("Lou", Gender.FEMALE, 8, shop, null);
        int before = child.getChristmasMagic();

        shop.performAutomaticActivities();

        assertEquals(before + Entertainable.ENTERTAIN_MAGIC_GAIN, child.getChristmasMagic());
    }

    @Test
    void dormitoryAndEnclosurePutOccupantsToRest() {
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 60, 4);
        Enclosure enclosure = new Enclosure("Enclos", 80, 4, true);
        Elf elf = new Elf("Albin", Gender.MALE, 120, chalet, null);
        Reindeer reindeer = new Reindeer("Tornade", Gender.FEMALE, 5, enclosure, null);
        elf.increaseTiredness(50);

        chalet.performAutomaticActivities();
        enclosure.performAutomaticActivities();

        assertTrue(elf.isResting());
        assertTrue(reindeer.isResting());
        assertEquals(50 - 20, elf.getTiredness());
    }

    @Test
    void confectioneryFeedsHungryOccupantsFromStorage() {
        Confectionery confectionery = new Confectionery("Confiserie", 30, 5);
        Storage storage = new Storage("Réserve");
        storage.addFood(Food.OATMEAL, 2);
        Elf elf = new Elf("Albin", Gender.MALE, 120, confectionery, null);
        elf.increaseHungriness(60);

        confectionery.performAutomaticActivities(List.of(storage));

        assertEquals(60 - Food.OATMEAL.getNutritionalValue(), elf.getHungriness());
        assertEquals(1, storage.getQuantity(Food.OATMEAL));
    }
}
