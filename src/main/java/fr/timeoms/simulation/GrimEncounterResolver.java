package fr.timeoms.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

/** Décide si une rencontre funèbre a lieu dans un bâtiment, qui est la proie et qui est le prédateur. */
public class GrimEncounterResolver {
    /** Magie de Noël perdue par chaque témoin. */
    public static final int GRIM_ENCOUNTER_MAGIC_LOSS = 50;

    /** Poids d'une victime au repos dans le tirage. */
    public static final int RESTING_TARGET_WEIGHT = 6;
    /** Poids d'une victime bruyante dans le tirage. */
    public static final int NOISY_TARGET_WEIGHT = 3;
    /** Poids d'une victime ordinaire dans le tirage. */
    public static final int NORMAL_TARGET_WEIGHT = 1;

    /** Poids d'un lycanthrope comme prédateur dans le tirage. */
    public static final int LYCANTHROPE_PREDATOR_WEIGHT = 4;
    /** Poids des autres créatures comme prédateurs. */
    public static final int DEFAULT_PREDATOR_WEIGHT = 1;

    /** Probabilité de base d'une rencontre quand il y a un prédateur et une victime. */
    public static final double BASE_ENCOUNTER_PROBABILITY = 0.25;
    /** Bonus de probabilité si un lycanthrope est présent. */
    public static final double LYCANTHROPE_PROBABILITY_BONUS = 0.25;
    /** Bonus de probabilité si un humanoïde est au repos. */
    public static final double RESTING_VICTIM_PROBABILITY_BONUS = 0.20;
    /** Bonus de probabilité si un humanoïde est bruyant (et aucun au repos). */
    public static final double NOISY_VICTIM_PROBABILITY_BONUS = 0.10;
    /** Probabilité maximale d'une rencontre. */
    public static final double MAX_ENCOUNTER_PROBABILITY = 0.90;

    private final SimulationEventBus eventBus;
    private final Random random;

    /**
     * Crée le résolveur avec un générateur aléatoire imposé (utile pour les tests).
     *
     * @param eventBus bus d'événements pour le journal
     * @param random générateur aléatoire, non nul
     */
    public GrimEncounterResolver(SimulationEventBus eventBus, Random random) {
        this.eventBus = eventBus;
        this.random = Objects.requireNonNull(random, "Le générateur aléatoire ne peut pas être nul");
    }

    /**
     * Crée le résolveur avec un générateur aléatoire normal.
     *
     * @param eventBus bus d'événements pour le journal
     */
    public GrimEncounterResolver(SimulationEventBus eventBus) {
        this(eventBus, new Random());
    }

    /**
     * @param humanoid la victime possible
     * @return son poids dans le tirage (0 si nul)
     */
    public int getTargetWeight(Humanoid humanoid) {
        if (humanoid == null) {
            return 0;
        }
        if (humanoid.isResting()) {
            return RESTING_TARGET_WEIGHT;
        }
        if (humanoid.isNoisy()) {
            return NOISY_TARGET_WEIGHT;
        }
        return NORMAL_TARGET_WEIGHT;
    }

    /**
     * @param creature le prédateur possible
     * @return son poids dans le tirage (0 si nul)
     */
    public int getPredatorWeight(Creature creature) {
        if (creature == null) {
            return 0;
        }
        return creature instanceof Lycanthrope ? LYCANTHROPE_PREDATOR_WEIGHT : DEFAULT_PREDATOR_WEIGHT;
    }

    /**
     * Calcule la probabilité qu'une rencontre funèbre ait lieu.
     *
     * @param creatures les prédateurs présents
     * @param humanoids les victimes possibles
     * @return la probabilité, 0 s'il manque l'un des deux camps
     */
    public double computeEncounterProbability(List<Creature> creatures, List<Humanoid> humanoids) {
        if (creatures == null || creatures.isEmpty() || humanoids == null || humanoids.isEmpty()) {
            return 0.0;
        }
        double probability = BASE_ENCOUNTER_PROBABILITY;
        if (creatures.stream().anyMatch(c -> c instanceof Lycanthrope)) {
            probability += LYCANTHROPE_PROBABILITY_BONUS;
        }
        if (humanoids.stream().anyMatch(Character::isResting)) {
            probability += RESTING_VICTIM_PROBABILITY_BONUS;
        } else if (humanoids.stream().anyMatch(Character::isNoisy)) {
            probability += NOISY_VICTIM_PROBABILITY_BONUS;
        }
        return Math.min(MAX_ENCOUNTER_PROBABILITY, probability);
    }

    /**
     * Tire au sort le prédateur, les lycanthropes ayant plus de chances.
     *
     * @param creatures les prédateurs possibles
     * @return le prédateur choisi, ou {@code null} s'il n'y en a pas
     */
    public Creature selectPredator(List<Creature> creatures) {
        if (creatures == null || creatures.isEmpty()) {
            return null;
        }
        int totalWeight = 0;
        for (Creature creature : creatures) {
            totalWeight += getPredatorWeight(creature);
        }
        int pick = random.nextInt(totalWeight);
        int cumulative = 0;
        for (Creature creature : creatures) {
            cumulative += getPredatorWeight(creature);
            if (pick < cumulative) {
                return creature;
            }
        }
        return creatures.getLast();
    }

    /**
     * Tire au sort la victime, les humanoïdes au repos ou bruyants ayant plus de chances.
     *
     * @param humanoids les victimes possibles
     * @return la victime choisie, ou {@code null} s'il n'y en a pas
     */
    public Humanoid selectVictim(List<Humanoid> humanoids) {
        if (humanoids == null || humanoids.isEmpty()) {
            return null;
        }
        int totalWeight = 0;
        for (Humanoid humanoid : humanoids) {
            totalWeight += getTargetWeight(humanoid);
        }
        int pick = random.nextInt(totalWeight);
        int cumulative = 0;
        for (Humanoid humanoid : humanoids) {
            cumulative += getTargetWeight(humanoid);
            if (pick < cumulative) {
                return humanoid;
            }
        }
        return humanoids.getLast();
    }

    /**
     * Tente une rencontre funèbre dans un bâtiment.
     *
     * @param building le bâtiment à examiner
     * @return le résultat si une rencontre a eu lieu, sinon vide
     */
    public Optional<GrimEncounterResult> resolve(Building building) {
        if (building == null) {
            return Optional.empty();
        }

        List<Creature> creatures = new ArrayList<>();
        List<Humanoid> humanoids = new ArrayList<>();
        for (Character c : building.getCharacters()) {
            if (c instanceof Creature creature && isActivePredator(creature)) {
                creatures.add(creature);
            } else if (c instanceof Humanoid humanoid) {
                humanoids.add(humanoid);
            }
        }

        if (creatures.isEmpty() || humanoids.isEmpty()) {
            return Optional.empty();
        }

        double probability = computeEncounterProbability(creatures, humanoids);
        if (random.nextDouble() >= probability) {
            return Optional.empty();
        }

        Creature predator = selectPredator(creatures);
        Humanoid victim = selectVictim(humanoids);
        return Optional.of(executeGrimEncounter(building, predator, victim));
    }

    /**
     * Fait dévorer la victime par le prédateur : la victime quitte la simulation et les témoins perdent de la magie de Noël.
     *
     * @param building le bâtiment de la rencontre
     * @param predator le prédateur
     * @param victim la victime
     * @return le détail de la rencontre
     * @throws NullPointerException si un paramètre est nul
     */
    public GrimEncounterResult executeGrimEncounter(Building building, Creature predator, Humanoid victim) {
        Objects.requireNonNull(building, "Le bâtiment ne peut pas être nul");
        Objects.requireNonNull(predator, "Le prédateur ne peut pas être nul");
        Objects.requireNonNull(victim, "La victime ne peut pas être nulle");

        victim.removeFromSimulation();

        List<Humanoid> witnesses = new ArrayList<>();
        for (Character c : building.getCharacters()) {
            if (c instanceof Humanoid witness && !witness.equals(victim)) {
                witness.decreaseMagic(GRIM_ENCOUNTER_MAGIC_LOSS);
                witnesses.add(witness);
            }
        }

        if (eventBus != null) {
            eventBus.log(
                    EventType.GRIM_ENCOUNTER,
                    "Rencontre funèbre dans " + building.getName() + " : "
                            + predator.getName() + " a dévoré " + victim.getName() + " ! "
                            + witnesses.size() + " témoin(s) perdent "
                            + GRIM_ENCOUNTER_MAGIC_LOSS + " de magie de Noël."
            );
        }

        return new GrimEncounterResult(building, predator, victim, witnesses, GRIM_ENCOUNTER_MAGIC_LOSS);
    }

    private boolean isActivePredator(Creature creature) {
        if (creature instanceof LivingSnowman snowman && snowman.isMelted()) {
            return false;
        }
        if (creature instanceof Lycanthrope lycan && !lycan.isAlive()) {
            return false;
        }
        return true;
    }
}
