package fr.timeoms.buildings;

import fr.timeoms.characters.ICharacter;

public class SantaHouse extends Building implements IMaintenable {
    private static final int DEFAULT_AREA = 120;
    // singleton car batiment unique dans le village
    private static SantaHouse instance;

    private SantaHouse() {
        super("Maison du Père Noël", DEFAULT_AREA, 0, DegreeCleanliness.GOOD, false);
    }

    public static SantaHouse getInstance() {
        if (instance == null) {
            instance = new SantaHouse();
        }
        return instance;
    }

    // utile pour reset entre deux parties ou tests
    public static void resetInstance() {
        instance = null;
    }

    @Override
    public void setOpen(boolean open) {
        // toujours ferme
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(ICharacter c) {
        return "La maison du Père Noël n'accueille aucun personnage";
    }
}
