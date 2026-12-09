package fr.timeoms.buildings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;
import fr.timeoms.events.SimulationEventBus;

/** Enclos : réservé aux créatures d'une seule espèce, avec au plus une meute de loups-garous. */
public class Enclosure extends Building implements IMaintenable {

    // une seule meute max par enclos, les solitaires peuvent quand meme cohabiter
    private Pack pack;

    /**
     * Crée un enclos.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     * @param open {@code true} si l'enclos est ouvert
     */
    public Enclosure(String name, int area, int capacity, DegreeCleanliness indicator, boolean open) {
        // certains enclos sont ouverts, d'autres fermes
        super(name, area, capacity, indicator, open);
    }

    /**
     * Crée un enclos propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param open {@code true} si l'enclos est ouvert
     */
    public Enclosure(String name, int area, int capacity, boolean open) {
        this(name, area, capacity, DegreeCleanliness.GOOD, open);
    }

    // retourne le type concret d'espece actuellement dans l'enclos (null si vide)
    /** @return l'espèce présente dans l'enclos, ou {@code null} s'il est vide */
    public Class<? extends Character> getCurrentSpecies() {
        if (getCharacters().isEmpty()) {
            return null;
        }
        return getCharacters().iterator().next().getClass();
    }

    // permet aux creatures presentes de se reposer (rest() reduit aussi la fatigue)
    /** Fait se reposer toutes les créatures présentes. */
    public void restOccupants() {
        for (Character c : occupantsSnapshot()) {
            c.rest();
        }
    }

    // on peut dormir meme dans un enclos sale, seules les activites sont penalisees
    /** Fait dormir les occupants. */
    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        restOccupants();
    }

    /** @return la meute de l'enclos, s'il y en a une */
    public Optional<Pack> getPack() {
        return hasPack() ? Optional.of(pack) : Optional.empty();
    }

    // une meute dont tous les membres sont partis ne compte plus
    /** @return {@code true} si l'enclos abrite une meute non vide */
    public boolean hasPack() {
        return pack != null && !pack.isEmpty();
    }

    /**
     * Installe une meute dans l'enclos.
     *
     * @param pack la meute, ou {@code null}
     * @throws IllegalStateException s'il y a déjà une autre meute
     */
    public void setPack(Pack pack) {
        if (hasPack() && pack != null && this.pack != pack) {
            throw new IllegalStateException("Une seule meute autorisée par enclos");
        }
        this.pack = pack;
    }

    /** Retire la meute de l'enclos. */
    public void removePack() {
        this.pack = null;
    }

    /** @return les loups-garous solitaires présents */
    public List<Lycanthrope> getSolitaryLycanthropes() {
        List<Lycanthrope> solitaries = new ArrayList<>();
        for (Character c : getCharacters()) {
            if (c instanceof Lycanthrope lycan && lycan.isSolitary()) {
                solitaries.add(lycan);
            }
        }
        return solitaries;
    }

    // verifie si un male adulte solitaire et une femelle adulte solitaire peuvent fonder une meute ici
    /** @return {@code true} si un mâle adulte et une femelle adulte solitaires peuvent fonder une meute */
    public boolean canFoundNewPack() {
        if (hasPack()) return false;
        boolean hasMaleSolitary = false;
        boolean hasFemaleSolitary = false;
        for (Lycanthrope lycan : getSolitaryLycanthropes()) {
            if (lycan.isAdult()) {
                if (lycan.getGender() == Gender.MALE) hasMaleSolitary = true;
                if (lycan.getGender() == Gender.FEMALE) hasFemaleSolitary = true;
            }
        }
        return hasMaleSolitary && hasFemaleSolitary;
    }

    // tous les solitaires de l'enclos forment la nouvelle meute, avec sa hierarchie
    /**
     * Fonde une meute avec les loups-garous solitaires de l'enclos.
     *
     * @param packName nom de la nouvelle meute
     * @param eventBus bus d'événements de la meute
     * @return la nouvelle meute, ou vide si la fondation est impossible
     */
    public Optional<Pack> foundNewPack(String packName, SimulationEventBus eventBus) {
        if (!canFoundNewPack()) {
            return Optional.empty();
        }
        Pack newPack = new Pack(packName, eventBus);
        newPack.createHierarchy(getSolitaryLycanthropes());
        this.pack = newPack;
        return Optional.of(newPack);
    }

    /** Refuse les non-créatures, une autre espèce et une meute étrangère. */
    @Override
    protected String getRestrictionReason(Character c) {
        if (!(c instanceof Creature)) {
            return "Enclos réservé aux créatures";
        }

        // contrainte d'espece unique dans l'enclos
        Class<? extends Character> species = getCurrentSpecies();
        if (species != null && !species.equals(c.getClass())) {
            return "Cet enclos accueille déjà une autre espèce";
        }

        if (c instanceof Lycanthrope lycan && !lycan.isSolitary() && hasPack() && pack != lycan.getPack()) {
            return "Cet enclos abrite déjà une autre meute";
        }

        return null;
    }
}
