package fr.timeoms.buildings;

import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;

public class Playground extends Building implements IMaintenable {
    // coefficient x2 car l'aire de jeux necessite un entretien frequent
    public static final double DIRTINESS_MULTIPLIER = 2.0;

    public Playground(String name, int area, int capacity, DegreeCleanliness indicator) {
        // aire de jeux toujours ouverte (open = true), accessible aux humanoides et aux creatures
        super(name, area, capacity, indicator, true);
    }

    public Playground(String name, int area, int capacity) {
        this(name, area, capacity, DegreeCleanliness.GOOD);
    }

    // double fonction : divertissement + comportement d'etre fantastique
    public boolean canEntertainHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof Entertainable;
    }

    public boolean canBehaveAsFantasticBeingHere(Character c) {
        if (c == null || !getCharacters().contains(c)) return false;
        return c instanceof FantasticBeing;
    }

    @Override
    protected boolean alreadyEntertainsOccupants() {
        return true;
    }

    // un personnage ayant les deux capacites (ex: Elf) effectue bien les deux activites !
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

    public boolean requiresFrequentMaintenance() {
        return true;
    }

    @Override
    public double getDirtinessMultiplier() {
        return DIRTINESS_MULTIPLIER;
    }

    @Override
    public void setOpen(boolean open) {
        // une aire de jeux reste toujours en exterieur (ouverte)
        super.setOpen(true);
    }
}
