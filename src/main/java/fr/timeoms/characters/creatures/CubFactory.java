package fr.timeoms.characters.creatures;

import java.util.Random;

import fr.timeoms.characters.Gender;

// factory des louveteaux : un seul endroit pour decider a quoi ressemble un nouveau-ne
/** Fabrique de louveteaux : décide à quoi ressemble un nouveau-né. */
public final class CubFactory {
    /** Force minimale d'un louveteau. */
    public static final int MIN_CUB_STRENGTH = 10;
    /** Force maximale d'un louveteau. */
    public static final int MAX_CUB_STRENGTH = 30;
    // un nouveau-ne n'a presque pas de magie, sinon chaque portee ferait gagner la partie
    /** Magie de Noël d'un louveteau à sa naissance. */
    public static final int CUB_INITIAL_MAGIC = 10;

    private CubFactory() {
    }

    /**
     * Crée un louveteau de 0 an dans la tanière de sa mère, avec un genre, une force et une impétuosité tirés au hasard.
     *
     * @param mother la mère
     * @param number numéro du petit dans la portée (sert à son nom)
     * @param random source de hasard
     * @return le nouveau louveteau
     */
    public static Lycanthrope createCub(Lycanthrope mother, int number, Random random) {
        Gender gender = random.nextBoolean() ? Gender.MALE : Gender.FEMALE;
        int strength = MIN_CUB_STRENGTH + random.nextInt(MAX_CUB_STRENGTH - MIN_CUB_STRENGTH + 1);
        double impetuosity = Lycanthrope.MIN_IMPETUOSITY
                + random.nextDouble() * (Lycanthrope.MAX_IMPETUOSITY - Lycanthrope.MIN_IMPETUOSITY);
        // le petit nait dans la taniere de sa mere
        return new Lycanthrope("Petit de " + mother.getName() + " " + number, gender, 0,
                CUB_INITIAL_MAGIC, strength, impetuosity,
                mother.getCurrentBuilding(), mother.getSimulationEventBus());
    }
}
