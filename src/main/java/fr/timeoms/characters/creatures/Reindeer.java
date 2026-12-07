package fr.timeoms.characters.creatures;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.events.SimulationEventBus;

public class Reindeer extends Creature {
    public static final int DEFAULT_INITIAL_MAGIC = 80;
    public static final String SPECIES_SOUND = "Snort ! *tintement de clochettes*";

    public Reindeer(String name, Gender gender, int age, int christmasMagic,
                    Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
    }

    public Reindeer(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }
}
