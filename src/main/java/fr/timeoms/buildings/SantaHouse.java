package fr.timeoms.buildings;

import fr.timeoms.characters.Character;

/** Maison du Père Noël : bâtiment unique du village, sans occupants. */
public class SantaHouse extends Building implements IMaintenable {
    private static final int DEFAULT_AREA = 120;
    // singleton car batiment unique dans le village
    private static SantaHouse instance;

    private SantaHouse() {
        super("Maison du Père Noël", DEFAULT_AREA, 0, DegreeCleanliness.GOOD, false);
    }

    /** @return l'unique maison du Père Noël, créée au premier appel */
    public static SantaHouse getInstance() {
        if (instance == null) {
            instance = new SantaHouse();
        }
        return instance;
    }

    // utile pour reset entre deux parties ou tests
    /** Supprime l'instance pour une nouvelle partie. */
    public static void resetInstance() {
        instance = null;
    }

    /** La maison reste toujours fermée. */
    @Override
    public void setOpen(boolean open) {
        // toujours ferme
        super.setOpen(false);
    }

    /** La maison n'accueille aucun personnage. */
    @Override
    protected String getRestrictionReason(Character c) {
        return "La maison du Père Noël n'accueille aucun personnage";
    }
}
