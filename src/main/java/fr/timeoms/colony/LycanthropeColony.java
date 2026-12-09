package fr.timeoms.colony;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import fr.timeoms.buildings.Enclosure;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.creatures.DominationResolver;
import fr.timeoms.characters.creatures.Howl;
import fr.timeoms.characters.creatures.HowlMediator;
import fr.timeoms.characters.creatures.HowlType;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.util.Sorting;
import fr.timeoms.village.SantaVillage;

// toutes les meutes du village : les meutes sont lues dans les enclos, donc jamais de liste a resynchroniser
public class LycanthropeColony {
    public static final double DOMINATION_ATTEMPT_PROBABILITY = 0.30;
    public static final double AGING_PROBABILITY = 0.05;
    public static final double HOWL_PROBABILITY = 0.25;
    public static final double HUMAN_TRANSFORMATION_PROBABILITY = 0.02;

    private final SantaVillage village;
    private final SimulationEventBus eventBus;
    private final HowlMediator howlMediator;
    private final DominationResolver dominationResolver;
    private boolean wasMatingSeason;
    private int foundedPacks;

    public LycanthropeColony(SantaVillage village, SimulationEventBus eventBus) {
        this.village = village;
        this.eventBus = eventBus;
        this.howlMediator = new HowlMediator(eventBus);
        this.dominationResolver = new DominationResolver(howlMediator);
    }

    // les 6 etapes du sujet, en O(nombre de lycanthropes + nombre d'enclos)
    public void advanceColonyTurn(boolean isMatingSeason, Random random) {
        refreshMediator();
        foundNewPacks();
        if (isMatingSeason && !wasMatingSeason) {
            reproduce(random);
        }
        wasMatingSeason = isMatingSeason;
        evolveHierarchies(random);
        ageSomeLycanthropes(random);
        randomHowls(random);
        transformSomeIntoHumans(random);
    }

    // la forme humaine ne dure qu'un tour, et le mediateur suit les naissances et les departs
    private void refreshMediator() {
        for (Lycanthrope lycan : List.copyOf(howlMediator.getLycanthropes())) {
            if (!lycan.isAlive()) {
                howlMediator.unregister(lycan);
            }
        }
        for (Lycanthrope lycan : getAllLycanthropes()) {
            lycan.transformToLycanthrope();
            howlMediator.register(lycan);
        }
    }

    private void foundNewPacks() {
        for (Enclosure enclosure : getEnclosures()) {
            if (enclosure.canFoundNewPack()) {
                foundedPacks++;
                enclosure.foundNewPack("Meute n°" + foundedPacks + " (" + enclosure.getName() + ")", eventBus)
                        .ifPresent(pack -> logEvent("Une nouvelle meute est fondée : " + pack.getName() + "."));
            }
        }
    }

    // une seule portee par saison des amours, au moment ou elle commence
    private void reproduce(Random random) {
        for (Pack pack : getPacks()) {
            int room = village.getMaxCapacity() - village.getTotalCharacterCount();
            for (Lycanthrope cub : pack.reproduce(true, random, room)) {
                howlMediator.register(cub);
            }
        }
    }

    private void evolveHierarchies(Random random) {
        for (Pack pack : getPacks()) {
            List<Lycanthrope> members = List.copyOf(pack.getMembers());
            if (members.size() >= 2 && random.nextDouble() < DOMINATION_ATTEMPT_PROBABILITY) {
                Lycanthrope aggressor = members.get(random.nextInt(members.size()));
                Lycanthrope target = members.get(random.nextInt(members.size()));
                dominationResolver.attemptDomination(aggressor, target);
            }
            pack.decreaseRanksNaturally();
            pack.declareOmegas();
            pack.disperseOutcasts(random);
        }
    }

    private void ageSomeLycanthropes(Random random) {
        for (Lycanthrope lycan : getAllLycanthropes()) {
            if (random.nextDouble() < AGING_PROBABILITY) {
                lycan.ageUp();
            }
        }
    }

    // une voix par meute au plus, sinon le journal est noye sous les hurlements
    private void randomHowls(Random random) {
        for (Pack pack : getPacks()) {
            if (random.nextDouble() < HOWL_PROBABILITY) {
                List<Lycanthrope> members = List.copyOf(pack.getMembers());
                howlMediator.broadcast(new Howl(members.get(random.nextInt(members.size())), HowlType.PACK_AFFILIATION));
            }
        }
    }

    private void transformSomeIntoHumans(Random random) {
        for (Lycanthrope lycan : getAllLycanthropes()) {
            if (random.nextDouble() < HUMAN_TRANSFORMATION_PROBABILITY && lycan.transformIntoHuman(random)) {
                howlMediator.unregister(lycan);
            }
        }
    }

    public List<Enclosure> getEnclosures() {
        return village.getBuildingsOfType(Enclosure.class);
    }

    public List<Pack> getPacks() {
        List<Pack> packs = new ArrayList<>();
        for (Enclosure enclosure : getEnclosures()) {
            enclosure.getPack().ifPresent(packs::add);
        }
        return packs;
    }

    // classement pour l'onglet colonie : la meute la plus forte en premier
    public List<Pack> getPacksByStrength() {
        return Sorting.mergeSort(getPacks(), Comparator.comparingInt(Pack::getTotalStrength).reversed());
    }

    // une fiche par meute, de la plus forte a la plus faible, avec son enclos
    public List<PackReport> getPackReports() {
        List<PackReport> reports = new ArrayList<>();
        for (Enclosure enclosure : getEnclosures()) {
            enclosure.getPack().ifPresent(pack -> reports.add(PackReport.of(pack, enclosure)));
        }
        return Sorting.mergeSort(reports, Comparator.comparingInt(PackReport::totalStrength).reversed());
    }

    public List<Lycanthrope> getAllLycanthropes() {
        List<Lycanthrope> lycanthropes = new ArrayList<>();
        for (Enclosure enclosure : getEnclosures()) {
            for (Character c : enclosure.getCharacters()) {
                if (c instanceof Lycanthrope lycan && lycan.isAlive()) {
                    lycanthropes.add(lycan);
                }
            }
        }
        return lycanthropes;
    }

    public List<Lycanthrope> getSolitaries() {
        List<Lycanthrope> solitaries = new ArrayList<>();
        for (Lycanthrope lycan : getAllLycanthropes()) {
            if (lycan.isSolitary()) {
                solitaries.add(lycan);
            }
        }
        return solitaries;
    }

    public HowlMediator getHowlMediator() {
        return howlMediator;
    }

    public DominationResolver getDominationResolver() {
        return dominationResolver;
    }

    public String describe() {
        StringBuilder sb = new StringBuilder("Colonie : " + getPacks().size() + " meute(s), "
                + getSolitaries().size() + " solitaire(s)\n");
        for (Pack pack : getPacks()) {
            sb.append(pack).append('\n').append(pack.describeMembers());
        }
        return sb.toString();
    }

    private void logEvent(String message) {
        if (eventBus != null) {
            eventBus.log(EventType.INFO, message);
        }
    }
}
