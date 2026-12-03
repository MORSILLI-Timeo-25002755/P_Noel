package fr.timeoms.characters;

import fr.timeoms.Events.EventType;
import fr.timeoms.Events.SimulationEventBus;
import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.foods.Food;

public abstract class Character {
    private String name, sex;
    private int age, hungriness, tiredness, christmasMagic;
    private CharacterState state;
    private Building current;
    private final int DEFAULT_HUNGRINESS = 0;
    private final int DEFAULT_TIREDNESS = 0;
    private SimulationEventBus eventBus;

    public Character(String name, String sex, int age, int christmas_magic, Building current, SimulationEventBus eventBus) {
        this.name = name;
        this.sex = sex;
        this.age = age;
        this.hungriness = DEFAULT_HUNGRINESS; // 100 il a faim
        this.tiredness = DEFAULT_TIREDNESS;
        this.christmasMagic = christmas_magic;
        this.state = CharacterState.ACTIVITY;
        this.current = current;
        current.addCharacter(this);
        ClockTower.addTotal(christmas_magic);
        this.eventBus = eventBus;
    }

    public int getChristmasMagic() {
        return christmasMagic;
    }

    public abstract void sound();

    public void move(Building building) {
        current.removeCharacter(this);
        building.addCharacter(this);
    }

    public void setState(CharacterState state) {
        if(this.state.equals(state) && state.equals(CharacterState.REST))
            eventBus.log(EventType.WARNING, "Tu dormais déjà");
        else if(this.state.equals(state) && state.equals(CharacterState.ACTIVITY))
            eventBus.log(EventType.WARNING, "Heuuuuu, tu activityais déjà");
        else {
            if(state.equals(CharacterState.ACTIVITY))
                eventBus.log(EventType.WARNING, "Le personnage est en actiivté");
            else
                eventBus.log(EventType.WARNING, "Le personnage est en entrain de dormir");

            this.state = state;
        }
    }

    public void eat(Food food) {
        if(state.equals(CharacterState.ACTIVITY))
            hungriness = Math.max(0, hungriness - food.getValue());
        else
            eventBus.log(EventType.WARNING, "Le personnage dort");
    }

    public void addChristmasMagic(int value) {

        if(christmasMagic > 0 && christmasMagic + value < 0) {
            ClockTower.addTotal(-christmasMagic);
            christmasMagic = 0;
            return;
        }

        if(christmasMagic + value < 0)
            return;

        if(christmasMagic < 1000 && christmasMagic + value > 1000) {
            ClockTower.addTotal(1000- christmasMagic);
            christmasMagic = 1000;
            return;
        }

        if(christmasMagic + value > 1000)
            return;

        christmasMagic += value;
        ClockTower.addTotal(value);
    }

    @Override
    public String toString() {
        return "Character{" +
                "name='" + name + '\'' +
                ", sex='" + sex + '\'' +
                ", age=" + age +
                ", hungriness=" + hungriness +
                ", tiredness=" + tiredness +
                ", christmas_magic=" + christmasMagic +
                ", state=" + state +
                '}';
    }
}
