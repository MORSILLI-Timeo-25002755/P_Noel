package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.SimulationEventBus;

public abstract non-sealed class Humanoid extends Character {
    private boolean working;

    protected Humanoid(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.working = false;
    }

    public boolean isWorking() {
        return working;
    }

    public void setWorking(boolean working) {
        this.working = working;
    }
}
