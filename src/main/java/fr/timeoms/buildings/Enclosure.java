package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;

public class Enclosure extends Building implements IMaintenable {

    // TODO a decommenter quand Pack (#22) et Lycanthrope (#7 / #20) seront implementes
    // une seule meute max par enclos, les solitaires peuvent quand meme cohabiter
    // private Pack pack;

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

    // TODO passerelle meute de lycanthropes a decommenter quand Pack (#22) et Lycanthrope (#7 / #20) seront faits
    // public Optional<Pack> getPack() {
    //     return Optional.ofNullable(pack);
    // }
    //
    // public boolean hasPack() {
    //     return pack != null;
    // }
    //
    // public void setPack(Pack pack) {
    //     if (this.pack != null && pack != null && !this.pack.equals(pack)) {
    //         throw new IllegalStateException("Une seule meute autorisée par enclos");
    //     }
    //     this.pack = pack;
    // }
    //
    // public void removePack() {
    //     this.pack = null;
    // }
    //
    // // verifie si un male adulte solitaire et une femelle adulte solitaire peuvent fonder une meute ici
    // public boolean canFoundNewPack() {
    //     if (hasPack()) return false;
    //     boolean hasMaleSolitary = false;
    //     boolean hasFemaleSolitary = false;
    //     for (Character c : getCharacters()) {
    //         if (c instanceof Lycanthrope lycan && lycan.isSolitary() && lycan.isAdult()) {
    //             if (lycan.getGender() == Gender.MALE) hasMaleSolitary = true;
    //             if (lycan.getGender() == Gender.FEMALE) hasFemaleSolitary = true;
    //         }
    //     }
    //     return hasMaleSolitary && hasFemaleSolitary;
    // }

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

        // TODO a decommenter quand Lycanthrope (#7 / #20) et Pack (#22) seront implementes
        // if (c instanceof Lycanthrope lycan && !lycan.isSolitary()) {
        //     if (this.pack != null && !this.pack.equals(lycan.getPack())) {
        //         return "Cet enclos abrite déjà une autre meute";
        //     }
        // }

        return null;
    }
}
