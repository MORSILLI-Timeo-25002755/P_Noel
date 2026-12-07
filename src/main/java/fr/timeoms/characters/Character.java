package fr.timeoms.characters;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.foods.Food;

public abstract class Character {
    private static final int DEFAULT_HUNGRINESS = 0;
    private static final int DEFAULT_TIREDNESS = 0;
    private static final int MIN_HUNGRINESS = 0;
    private static final int MIN_CHRISTMAS_MAGIC = 0;
    private static final int MAX_CHRISTMAS_MAGIC = 1000;

    private String name;
    private String sex;
    private int age;
    private int hungriness;
    private int tiredness;
    private int christmasMagic;
    private CharacterState state;
    private Building current;
    private final SimulationEventBus eventBus;

    public Character(String name, String sex, int age, int christmasMagic, Building current, SimulationEventBus eventBus) {
        this.name = name;
        this.sex = sex;
        this.age = age;
        this.hungriness = DEFAULT_HUNGRINESS; // 100 : le personnage a faim
        this.tiredness = DEFAULT_TIREDNESS;
        this.christmasMagic = Math.clamp(christmasMagic, MIN_CHRISTMAS_MAGIC, MAX_CHRISTMAS_MAGIC);
        this.state = CharacterState.ACTIVITY;
        this.eventBus = eventBus;
        this.current = current;
        if (current != null) {
            current.addCharacter(this);
        }
        ClockTower.addTotal(this.christmasMagic);
    }

    public String getName() {
        return name;
    }

    public String getSex() {
        return sex;
    }

    public int getAge() {
        return age;
    }

    public int getHungriness() {
        return hungriness;
    }

    public int getTiredness() {
        return tiredness;
    }

    public int getChristmasMagic() {
        return christmasMagic;
    }

    public CharacterState getState() {
        return state;
    }

    public Building getCurrentBuilding() {
        return current;
    }

    public SimulationEventBus getSimulationEventBus() {
        return eventBus;
    }

    public abstract void sound();

    public boolean move(Building building) {
        if (building == null || building.equals(current)) {
            return false;
        }
        if (!building.canAccept(this)) {
            logEvent(EventType.WARNING, name + " ne peut pas entrer dans " + building.getName()
                    + " : " + building.getRejectionReason(this));
            return false;
        }
        if (current != null) {
            current.removeCharacter(this);
        }
        building.addCharacter(this);
        this.current = building;
        logEvent(EventType.INFO, name + " s'est déplacé vers " + building.getName());
        return true;
    }

    public void setState(CharacterState state) {
        if (state == null) {
            return;
        }
        if (this.state == state) {
            if (state == CharacterState.REST) {
                logEvent(EventType.WARNING, name + " dormait déjà.");
            } else {
                logEvent(EventType.WARNING, name + " était déjà en activité.");
            }
            return;
        }
        this.state = state;
        if (state == CharacterState.ACTIVITY) {
            logEvent(EventType.INFO, name + " est maintenant en activité.");
        } else {
            logEvent(EventType.INFO, name + " est en train de dormir.");
        }
    }

    public void eat(Food food) {
        if (food == null) {
            return;
        }
        if (state == CharacterState.ACTIVITY) {
            hungriness = Math.max(MIN_HUNGRINESS, hungriness - food.getNutritionalValue());
            logEvent(EventType.INFO, name + " mange : " + food.getDisplayName() + ".");
        } else {
            logEvent(EventType.WARNING, name + " dort et ne peut pas manger.");
        }
    }

    public void addChristmasMagic(int value) {
        int clamped = Math.clamp(christmasMagic + value, MIN_CHRISTMAS_MAGIC, MAX_CHRISTMAS_MAGIC);
        int delta = clamped - christmasMagic;
        if (delta == 0) {
            return;
        }
        christmasMagic = clamped;
        ClockTower.addTotal(delta);
    }

    protected void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }

    @Override
    public String toString() {
        return "Character{" +
                "name='" + name + '\'' +
                ", sex='" + sex + '\'' +
                ", age=" + age +
                ", hungriness=" + hungriness +
                ", tiredness=" + tiredness +
                ", christmasMagic=" + christmasMagic +
                ", state=" + state +
                '}';
    }
}
