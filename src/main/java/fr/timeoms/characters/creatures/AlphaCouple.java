package fr.timeoms.characters.creatures;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.events.EventType;

/** Couple α d'une meute : un mâle et une femelle adultes, les seuls à avoir le droit de se reproduire. */
public class AlphaCouple {
    /** Nombre minimal de louveteaux dans une portée. */
    public static final int MIN_LITTER_SIZE = 1;
    /** Nombre maximal de louveteaux dans une portée. */
    public static final int MAX_LITTER_SIZE = 7;

    private final Lycanthrope male;
    private final Lycanthrope female;

    /**
     * Forme le couple α.
     *
     * @param male le mâle α
     * @param female la femelle α
     * @throws IllegalArgumentException si l'un des deux est nul, si les genres ou l'âge adulte ne conviennent pas, ou si l'un n'est pas de rang α
     */
    public AlphaCouple(Lycanthrope male, Lycanthrope female) {
        if (male == null || female == null) {
            throw new IllegalArgumentException("Un couple α a besoin d'un mâle et d'une femelle");
        }
        if (male.getGender() != Gender.MALE || female.getGender() != Gender.FEMALE) {
            throw new IllegalArgumentException("Le couple α est formé d'un mâle et d'une femelle");
        }
        if (!male.isAdult() || !female.isAdult()) {
            throw new IllegalArgumentException("Le couple α doit être formé de deux adultes");
        }
        if (male.getRank() != DominationRank.ALPHA || female.getRank() != DominationRank.ALPHA) {
            throw new IllegalArgumentException("Les deux membres du couple doivent être α");
        }
        this.male = male;
        this.female = female;
    }

    /** @return le mâle α */
    public Lycanthrope getMale() {
        return male;
    }

    /** @return la femelle α */
    public Lycanthrope getFemale() {
        return female;
    }

    // portee de 1 a 7 jeunes, uniquement pendant la saison des amours
    /**
     * Fait naître une portée de 1 à 7 louveteaux, uniquement pendant la saison des amours.
     *
     * @param pack meute qui accueille les louveteaux
     * @param matingSeason {@code true} en saison des amours
     * @param random source de hasard
     * @return les louveteaux nés, liste vide hors saison
     */
    public List<Lycanthrope> reproduce(Pack pack, boolean matingSeason, Random random) {
        return reproduce(pack, matingSeason, random, Integer.MAX_VALUE);
    }

    // maxCubs : place restante dans le village, les petits ne passent pas par welcomeCharacter
    /**
     * Comme {@link #reproduce(Pack, boolean, Random)}, mais la portée s'arrête si la tanière est pleine ou si {@code maxCubs} est atteint.
     *
     * @param pack meute qui accueille les louveteaux
     * @param matingSeason {@code true} en saison des amours
     * @param random source de hasard
     * @param maxCubs nombre maximal de louveteaux (place restante dans le village)
     * @return les louveteaux nés, liste vide hors saison
     */
    public List<Lycanthrope> reproduce(Pack pack, boolean matingSeason, Random random, int maxCubs) {
        List<Lycanthrope> litter = new ArrayList<>();
        if (pack == null || random == null || !matingSeason) {
            return litter;
        }
        int size = MIN_LITTER_SIZE + random.nextInt(MAX_LITTER_SIZE - MIN_LITTER_SIZE + 1);
        // les jeunes sont gamma, ou beta s'il n'y a pas encore de beta dans la meute (index en O(1))
        DominationRank cubRank = pack.hasRank(DominationRank.BETA) ? DominationRank.GAMMA : DominationRank.BETA;
        Building den = female.getCurrentBuilding();

        for (int i = 1; i <= size && litter.size() < maxCubs; i++) {
            if (den != null && den.numberOfCharacters() >= den.getCapacity()) {
                logEvent(den.getName() + " est plein, la portée s'arrête à " + litter.size() + " petit(s).");
                break;
            }
            Lycanthrope cub = CubFactory.createCub(female, i, random);
            pack.addLycanthrope(cub, cubRank);
            litter.add(cub);
        }
        if (!litter.isEmpty()) {
            logEvent(male.getName() + " et " + female.getName() + " ont " + litter.size()
                    + " petit(s) dans la meute " + pack.getName() + ".");
        }
        return litter;
    }

    private void logEvent(String message) {
        if (female.getSimulationEventBus() != null) {
            female.getSimulationEventBus().log(EventType.INFO, message);
        }
    }

    /** @return un texte décrivant le couple */
    @Override
    public String toString() {
        return "AlphaCouple{" +
                "male=" + male +
                ", female=" + female +
                '}';
    }
}
