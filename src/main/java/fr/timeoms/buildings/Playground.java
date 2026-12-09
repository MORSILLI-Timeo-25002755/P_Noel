package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;

/** Aire de jeux : toujours ouverte, on s'y divertit et on y pratique la magie des êtres fantastiques. */
public class Playground extends Building implements IMaintenable {
    // coefficient x2 car l'aire de jeux necessite un entretien frequent
    /** Coefficient de salissure de l'aire de jeux. */
    public static final double DIRTINESS_MULTIPLIER = 2.0;

    /**
     * Crée une aire de jeux ouverte.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     * @param indicator état de propreté de départ
     */
    public Playground(String name, int area, int capacity, DegreeCleanliness indicator) {
        // aire de jeux toujours ouverte (open = true), accessible aux humanoides et aux creatures
        super(name, area, capacity, indicator, true);
    }

    /**
     * Crée une aire de jeux propre.
     *
     * @param name nom du bâtiment
     * @param area superficie en m²
     * @param capacity nombre maximum d'occupants
     */
    public Playground(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // double fonction : divertissement + comportement d'etre fantastique
    /**
     * @param c personnage à tester
     * @return {@code true} si le personnage est présent et peut se divertir
     */
    public boolean canEntertainHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof Entertainable;
    }

    /**
     * @param c personnage à tester
     * @return {@code true} si le personnage est présent et est un être fantastique
     */
    public boolean canBehaveAsFantasticBeingHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof FantasticBeing;
    }

    /** L'aire de jeux divertit déjà ses occupants. */
    @Override
    protected boolean alreadyEntertainsOccupants() {
        return true;
    }

    // un personnage ayant les deux capacites (ex: Elf) effectue bien les deux activites !
    /** Les occupants se divertissent et pratiquent leur magie, sauf si l'aire est trop sale. */
    @Override
    protected void executeBuildingActivities(Collection<Storage> storages) {
        if (isTooDirtyForActivity()) return;
        for (Character c : occupantsSnapshot()) {
            if (!canCharacterPerformActivity(c)) continue;
            boolean canFun = canEntertainHere(c);
            boolean canMagic = canBehaveAsFantasticBeingHere(c);
            if (canFun || canMagic) {
                wakeUp(c);
            }
            if (canFun && ((Entertainable) c).entertain()) {
                applyCleanlinessPenalty(c, Entertainable.ENTERTAIN_MAGIC_GAIN);
            }
            if (canMagic && ((FantasticBeing) c).behaveAsFantasticBeing()) {
                applyCleanlinessPenalty(c, FantasticBeing.FANTASTIC_MAGIC_GAIN);
            }
        }
    }

    /** @return toujours {@code true}, l'aire de jeux demande un entretien fréquent */
    public boolean requiresFrequentMaintenance() {
        return true;
    }

    /** @return le coefficient de salissure de l'aire de jeux */
    @Override
    public double getDirtinessMultiplier() {
        return DIRTINESS_MULTIPLIER;
    }

    /** L'aire de jeux reste toujours ouverte. */
    @Override
    public void setOpen(boolean open) {
        // une aire de jeux reste toujours en exterieur (ouverte)
        super.setOpen(true);
    }
}
