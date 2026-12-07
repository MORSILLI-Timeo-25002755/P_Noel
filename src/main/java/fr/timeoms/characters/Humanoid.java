package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.SimulationEventBus;

public abstract class Humanoid extends Character {

    protected Humanoid(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }
}
