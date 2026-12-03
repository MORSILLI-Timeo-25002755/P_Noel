package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.foods.Food;

public abstract class ICharacter {
    private String name, sex;
    private int age, hungriness, tiredness, christmas_magic;
    private CharacterState state;
    private Building currentLocation;

    public ICharacter(String name, String sex, int age, int christmas_magic, Building currentLocation) {
        this.name = name;
        this.sex = sex;
        this.age = age;
        this.hungriness = 0; // 100 il a faim
        this.tiredness = 0;
        this.christmas_magic = christmas_magic;
        this.state = CharacterState.ACTIVITY;
        this.currentLocation = currentLocation;
        currentLocation.addCharacter(this);
        ClockTower.addTotal(christmas_magic);
    }

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public Building getCurrentLocation() {return currentLocation;}

    public int getChristmas_magic() {
        return christmas_magic;
    }

    public abstract void sound();

    public void move(Building building) {
        currentLocation.removeCharacter(this);
        building.addCharacter(this);
    }

    public void setState(CharacterState state) {
        if(this.state.equals(state) && state.equals(CharacterState.REST))
            System.out.println("Heuuuuu, tu dormais déjà");
        else if(this.state.equals(state) && state.equals(CharacterState.ACTIVITY))
            System.out.println("Heuuuuu, tu activityais déjà");
        else {
            if(state.equals(CharacterState.ACTIVITY))
                System.out.println("Le personnage est en actiivté");
            else
                System.out.println("Le personnage est entrain de dormir");

            this.state = state;
        }
    }

    public void eat(Food food) {
        if(state.equals(CharacterState.ACTIVITY))
            hungriness = Math.max(0, hungriness - food.getValue());
        else
            System.out.println("Heuuuu, nan tu dors enfaiteee");
    }

    public void addChristmasMagic(int value) {

        if(christmas_magic > 0 && christmas_magic + value < 0) {
            ClockTower.addTotal(-christmas_magic);
            christmas_magic = 0;
            return;
        }

        if(christmas_magic + value < 0)
            return;

        if(christmas_magic < 1000 && christmas_magic + value > 1000) {
            ClockTower.addTotal(1000-christmas_magic);
            christmas_magic = 1000;
            return;
        }

        if(christmas_magic + value > 1000)
            return;

        christmas_magic += value;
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
                ", christmas_magic=" + christmas_magic +
                ", state=" + state +
                '}';
    }
}
