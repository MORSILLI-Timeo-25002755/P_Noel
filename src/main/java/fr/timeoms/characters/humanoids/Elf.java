package fr.timeoms.characters.humanoids;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.capabilities.Entertainable;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.SimulationEventBus;

public class Elf extends Humanoid implements Workable, Entertainable, FantasticBeing {
    public static final int DEFAULT_INITIAL_MAGIC = 100;
    public static final String SPECIES_SOUND = "Jingle-jangle ! Au travail les amis !";

    private Building workLocation;

    public Elf(String name, Gender gender, int age, int christmasMagic,
               Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.workLocation = current;
    }

    public Elf(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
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
