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

public class Enclosure extends Building implements IMaintenable {

    // une seule meute max par enclos, les solitaires peuvent quand meme cohabiter
    private Pack pack;

    public Enclosure(String name, int area, int capacity, DegreeCleanliness indicator, boolean open) {
        // certains enclos sont ouverts, d'autres fermes
        super(name, area, capacity, indicator, open);
    }

    public Enclosure(String name, int area, int capacity, boolean open) {
        this(name, area, capacity, DegreeCleanliness.GOOD, open);
    }

    // retourne le type concret d'espece actuellement dans l'enclos (null si vide)
    public Class<? extends Character> getCurrentSpecies() {
        if (getCharacters().isEmpty()) {
            return null;
        }
        return getCharacters().iterator().next().getClass();
    }

    // permet aux creatures presentes de se reposer (rest() reduit aussi la fatigue)
    public void restOccupants() {
        for (Character c : occupantsSnapshot()) {
            c.rest();
        }
    }

    // on peut dormir meme dans un enclos sale, seules les activites sont penalisees
    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        restOccupants();
    }

    public Optional<Pack> getPack() {
        return hasPack() ? Optional.of(pack) : Optional.empty();
    }

    // une meute dont tous les membres sont partis ne compte plus
    public boolean hasPack() {
        return pack != null && !pack.isEmpty();
    }

    public void setPack(Pack pack) {
        if (hasPack() && pack != null && this.pack != pack) {
            throw new IllegalStateException("Une seule meute autorisée par enclos");
        }
        this.pack = pack;
    }

    public void removePack() {
        this.pack = null;
    }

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
    public Optional<Pack> foundNewPack(String packName, SimulationEventBus eventBus) {
        if (!canFoundNewPack()) {
            return Optional.empty();
        }
        Pack newPack = new Pack(packName, eventBus);
        newPack.createHierarchy(getSolitaryLycanthropes());
        this.pack = newPack;
        return Optional.of(newPack);
    }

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
