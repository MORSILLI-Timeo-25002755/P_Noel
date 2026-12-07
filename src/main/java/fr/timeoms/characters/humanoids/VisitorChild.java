package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.events.SimulationEventBus;

public class VisitorChild extends Humanoid implements Entertainable {
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    public static final int MAGIC_MULTIPLIER = 2;
    public static final String SPECIES_SOUND = "Wouah ! C'est trop magique ici !";

    public VisitorChild(String name, Gender gender, int age, int christmasMagic,
                        Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }

    public VisitorChild(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    @Override
    public int getMagicMultiplier() {
        return MAGIC_MULTIPLIER;
    }

    @Override
    public int getEffectiveChristmasMagic() {
        return getChristmasMagic() * MAGIC_MULTIPLIER;
    }

    // Règle spéciale : un enfant visiteur se divertit partout où il se rend
    @Override
    public boolean moveTo(Building target) {
        boolean moved = super.moveTo(target);
        if (moved && !isResting() && !isExhausted()) {
            entertain();
        }
        return moved;
    }

    // Permet au moteur de simulation de déclencher le divertissement dans n'importe quel bâtiment occupé
    public boolean entertainInCurrentBuilding() {
        if (getCurrentBuilding() == null) {
            return false;
        }
        return entertain();
    }
}
