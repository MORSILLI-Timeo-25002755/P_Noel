package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.SimulationEventBus;

public abstract class Creature extends Character {

    protected Creature(String name, Gender gender, int age, int christmasMagic,
                       Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }
}
