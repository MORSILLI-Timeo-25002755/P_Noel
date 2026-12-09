package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.events.SimulationEventBus;

/** Enfant visiteur : sa magie compte double et il se divertit partout où il va. */
public class VisitorChild extends Humanoid implements Entertainable {
    /** Magie de Noël de départ d'un enfant visiteur. */
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    /** Multiplicateur appliqué à sa magie de Noël. */
    public static final int MAGIC_MULTIPLIER = 2;
    /** Cri de l'enfant visiteur. */
    public static final String SPECIES_SOUND = "Wouah ! C'est trop magique ici !";

    /**
     * Crée un enfant visiteur avec une magie de Noël de départ choisie.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public VisitorChild(String name, Gender gender, int age, int christmasMagic,
                        Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }

    /**
     * Crée un enfant visiteur avec la magie de Noël de départ par défaut.
     *
     * @param name nom
     * @param gender genre
     * @param age âge
     * @param current bâtiment où il apparaît
     * @param eventBus bus d'événements qui alimente le journal
     */
    public VisitorChild(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri de l'enfant visiteur */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    /** @return le multiplicateur de magie de l'enfant */
    @Override
    public int getMagicMultiplier() {
        return MAGIC_MULTIPLIER;
    }

    /** @return sa magie de Noël multipliée par {@link #MAGIC_MULTIPLIER} */
    @Override
    public int getEffectiveChristmasMagic() {
        return getChristmasMagic() * MAGIC_MULTIPLIER;
    }

    // Règle spéciale : un enfant visiteur se divertit partout où il se rend
    /**
     * Déplace l'enfant, puis le fait se divertir dans le nouveau bâtiment s'il n'est ni au repos ni épuisé.
     *
     * @param target bâtiment d'arrivée
     * @return vrai si le déplacement a eu lieu
     */
    @Override
    public boolean moveTo(Building target) {
        boolean moved = super.moveTo(target);
        if (moved && !isResting() && !isExhausted()) {
            entertain();
        }
        return moved;
    }

    // Permet au moteur de simulation de déclencher le divertissement dans n'importe quel bâtiment occupé
    /**
     * Fait se divertir l'enfant dans le bâtiment où il se trouve.
     *
     * @return vrai si le divertissement a eu lieu
     */
    public boolean entertainInCurrentBuilding() {
        if (getCurrentBuilding() == null) {
            return false;
        }
        return entertain();
    }
}
