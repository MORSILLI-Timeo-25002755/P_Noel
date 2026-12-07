package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.SimulationEventBus;

public class PostalElf extends Humanoid implements Workable {
    public static final int DEFAULT_INITIAL_MAGIC = 80;
    public static final String SPECIES_SOUND = "Courrier pour le Père Noël !";

    private Building workLocation;

    public PostalElf(String name, Gender gender, int age, int christmasMagic,
                     Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.workLocation = current;
    }

    public PostalElf(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    @Override
    public Building getWorkLocation() {
        return workLocation;
    }

    @Override
    public void setWorkLocation(Building workLocation) {
        this.workLocation = workLocation;
    }
}
