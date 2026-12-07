package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;
import fr.timeoms.characters.behavior.IAuraFarmer;
import fr.timeoms.characters.behavior.IEntertainable;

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
    public boolean canEntertainHere(ICharacter c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer IEntertainable par Entertainable quand l'issue #5 sera faite
        return c instanceof IEntertainable;
    }

    public boolean canBehaveAsFantasticBeingHere(ICharacter c) {
        if (c == null || !getCharacters().contains(c)) return false;
        // TODO remplacer IAuraFarmer par FantasticBeing quand l'issue #5 sera faite
        return c instanceof IAuraFarmer;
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
