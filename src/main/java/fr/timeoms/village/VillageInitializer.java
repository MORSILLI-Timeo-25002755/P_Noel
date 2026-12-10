package fr.timeoms.village;

import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Confectionery;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.MagicSchool;
import fr.timeoms.buildings.Playground;
import fr.timeoms.buildings.PostOffice;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.ToyShop;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.NorthernSpirit;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.ChristmasFairy;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.PostalElf;
import fr.timeoms.characters.humanoids.VisitorChild;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;
import fr.timeoms.santa.SantaClaus;
import fr.timeoms.simulation.GameRules;

/**
 * Factory du village de départ : les 11 types de bâtiments, les 8 types de personnages
 * et les règles équilibrées de la partie.
 */
public final class VillageInitializer {
    /** Superficie maximale du village en m². */
    public static final int MAX_AREA = 1200;
    /** Nombre maximum de personnages dans le village. */
    public static final int MAX_CAPACITY = 40;

    // seuils calibres sur ce village (~3000 de magie au depart) en simulant 300 parties :
    // sans rien faire on perd ~70% du temps (colonie comprise), en gerant repos/faim on gagne en ~15 tours
    /** Magie de Noël à atteindre pour gagner. */
    public static final int VICTORY_MAGIC_THRESHOLD = 3850;
    /** Magie de Noël en dessous de laquelle on perd. */
    public static final int DEFEAT_MAGIC_THRESHOLD = 2000;
    /** Nombre d'actions du joueur par tour. */
    public static final int ACTIONS_PER_TURN = 4;

    private VillageInitializer() {
    }

    /** @return les règles de partie par défaut */
    public static GameRules defaultRules() {
        return new GameRules(VICTORY_MAGIC_THRESHOLD, DEFEAT_MAGIC_THRESHOLD, ACTIONS_PER_TURN);
    }

    // remet a zero les singletons pour pouvoir relancer une nouvelle partie
    /** Remet à zéro le Père Noël, sa maison et la tour de l'horloge. */
    public static void resetSingletons() {
        SantaClaus.resetInstance();
        SantaHouse.resetInstance();
        ClockTower.resetInstance();
    }

    /**
     * Construit le village de départ avec ses bâtiments, ses réserves et ses personnages.
     *
     * @param eventBus bus d'événements du journal
     * @return le village prêt à jouer
     */
    public static SantaVillage createDefaultVillage(SimulationEventBus eventBus) {
        resetSingletons();
        SantaVillage village = new SantaVillage(MAX_AREA, MAX_CAPACITY, eventBus);

        village.addBuilding(SantaHouse.getInstance());
        village.addBuilding(ClockTower.getInstance());

        Storage mainStorage = add(village, new Storage("Réserve principale"));
        Storage treatStorage = add(village, new Storage("Réserve de friandises"));
        mainStorage.addFood(Food.OATMEAL, 15);
        mainStorage.addFood(Food.BISCUIT, 15);
        mainStorage.addFood(Food.HOT_CHOCOLATE, 10);
        treatStorage.addFood(Food.CANDY, 20);
        treatStorage.addFood(Food.BARLEY_SUGAR, 15);
        treatStorage.addFood(Food.MARSHMALLOW, 10);

        DormitoryChalet maleChalet = add(village, new DormitoryChalet("Chalet des lutins", 60, 8));
        DormitoryChalet femaleChalet = add(village, new DormitoryChalet("Chalet des fées", 60, 8));
        Confectionery confectionery = add(village, new Confectionery("Confiserie Sucre d'orge", 40, 8));
        Workshop workshop = add(village, new Workshop("Atelier de jouets", 80, 8));
        PostOffice postOffice = add(village, new PostOffice("Bureau de poste", 50, 4));
        MagicSchool magicSchool = add(village, new MagicSchool("École de magie", 60, 6));
        ToyShop toyShop = add(village, new ToyShop("Boutique de jouets", 40, 6));
        Playground playground = add(village, new Playground("Aire de jeux", 100, 10));

        Enclosure reindeerEnclosure = add(village, new Enclosure("Enclos des rennes", 80, 6, true));
        Enclosure spiritEnclosure = add(village, new Enclosure("Clairière des esprits", 60, 4, true));
        Enclosure snowEnclosure = add(village, new Enclosure("Enclos enneigé", 80, 4, true));
        Enclosure packEnclosure = add(village, new Enclosure("Tanière de la meute", 100, 6, true));
        Enclosure solitaryEnclosure = add(village, new Enclosure("Bois des solitaires", 80, 4, true));

        place(village, new Elf("Albin", Gender.MALE, 120, null, eventBus), workshop);
        place(village, new Elf("Basile", Gender.MALE, 95, null, eventBus), workshop);
        place(village, new Elf("Cyprien", Gender.MALE, 140, null, eventBus), workshop);
        place(village, new Elf("Holly", Gender.FEMALE, 80, null, eventBus), playground);
        place(village, new Elf("Ernest", Gender.MALE, 200, null, eventBus), maleChalet);
        place(village, new ChristmasFairy("Clochette", Gender.FEMALE, 300, null, eventBus), workshop);
        place(village, new ChristmasFairy("Aurore", Gender.FEMALE, 250, null, eventBus), magicSchool);
        place(village, new ChristmasFairy("Perle", Gender.FEMALE, 180, null, eventBus), femaleChalet);
        place(village, new PostalElf("Shaco", Gender.MALE, 60, null, eventBus), postOffice);
        place(village, new PostalElf("Pia", Gender.FEMALE, 45, null, eventBus), postOffice);
        place(village, new VisitorChild("Lou", Gender.FEMALE, 8, null, eventBus), toyShop);
        place(village, new VisitorChild("Tom", Gender.MALE, 7, null, eventBus), playground);
        place(village, new VisitorChild("Inès", Gender.FEMALE, 9, null, eventBus), confectionery);

        place(village, new Reindeer("Tornade", Gender.FEMALE, 6, null, eventBus), reindeerEnclosure);
        place(village, new Reindeer("Comète", Gender.MALE, 8, null, eventBus), reindeerEnclosure);
        place(village, new Reindeer("Éclair", Gender.MALE, 5, null, eventBus), reindeerEnclosure);
        place(village, new NorthernSpirit("Boréal", Gender.MALE, 500, null, eventBus), spiritEnclosure);
        place(village, new NorthernSpirit("Aurora", Gender.FEMALE, 450, null, eventBus), spiritEnclosure);
        place(village, new LivingSnowman("Flocon", Gender.MALE, 2, null, eventBus), snowEnclosure);
        place(village, new LivingSnowman("Glaçon", Gender.MALE, 1, null, eventBus), snowEnclosure);

        // meute : ses membres ne se deplacent pas seuls (Pack arrive avec #22)
        int magic = Lycanthrope.DEFAULT_INITIAL_MAGIC;
        Lycanthrope fenrir = place(village,
                new Lycanthrope("Fenrir", Gender.MALE, 40, magic, 80, 1.2, null, eventBus), packEnclosure);
        Lycanthrope luna = place(village,
                new Lycanthrope("Luna", Gender.FEMALE, 35, magic, 70, 1.0, null, eventBus), packEnclosure);
        Lycanthrope akela = place(village,
                new Lycanthrope("Akela", Gender.MALE, 19, magic, 55, 1.6, null, eventBus), packEnclosure);
        Pack pack = new Pack("Meute de la tanière", eventBus);
        pack.createHierarchy(List.of(fenrir, luna, akela));
        packEnclosure.setPack(pack);
        place(village, new Lycanthrope("Loki", Gender.MALE, 28, magic, 60, 1.8, null, eventBus), solitaryEnclosure);
        place(village, new Lycanthrope("Selene", Gender.FEMALE, 24, magic, 50, 0.7, null, eventBus), solitaryEnclosure);

        return village;
    }

    private static <T extends Building> T add(SantaVillage village, T building) {
        village.addBuilding(building);
        return building;
    }

    private static <T extends Character> T place(SantaVillage village, T character, Building target) {
        village.welcomeCharacter(character, target);
        return character;
    }
}
