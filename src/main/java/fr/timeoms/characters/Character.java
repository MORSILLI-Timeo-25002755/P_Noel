package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;

// scellee : un personnage est soit un humanoide, soit une creature, rien d'autre
public abstract sealed class Character permits Humanoid, Creature {
    public static final int MIN_HUNGRINESS = 0;
    public static final int MAX_HUNGRINESS = 100;
    public static final int DEFAULT_HUNGRINESS = 0;

    public static final int MIN_TIREDNESS = 0;
    public static final int MAX_TIREDNESS = 100;
    public static final int DEFAULT_TIREDNESS = 0;
    public static final int DEFAULT_REST_RECOVERY = 20;
    public static final int DEFAULT_ACTIVITY_FATIGUE = 10;

    public static final int MIN_CHRISTMAS_MAGIC = 0;
    public static final int MAX_CHRISTMAS_MAGIC = 1000;

    private final String name;
    private final Gender gender;
    private int age;
    private int hungriness;
    private int tiredness;
    private int christmasMagic;
    private CharacterState state;
    private boolean noisy;
    private Building current;
    private final SimulationEventBus eventBus;

    protected Character(String name, Gender gender, int age, int christmasMagic,
                        Building current, SimulationEventBus eventBus) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du personnage ne peut pas être vide");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Le genre du personnage ne peut pas être nul");
        }
        if (age < 0) {
            throw new IllegalArgumentException("L'âge du personnage doit être positif ou nul");
        }
        if (christmasMagic < MIN_CHRISTMAS_MAGIC || christmasMagic > MAX_CHRISTMAS_MAGIC) {
            throw new IllegalArgumentException(
                    "La magie de Noël initiale doit être comprise entre "
                            + MIN_CHRISTMAS_MAGIC + " et " + MAX_CHRISTMAS_MAGIC
            );
        }

        this.name = name.trim();
        this.gender = gender;
        this.age = age;
        this.hungriness = DEFAULT_HUNGRINESS;
        this.tiredness = DEFAULT_TIREDNESS;
        this.christmasMagic = christmasMagic;
        this.state = CharacterState.ACTIVITY;
        this.noisy = false;
        this.eventBus = eventBus;
        if (current != null && current.addCharacter(this)) {
            this.current = current;
        }
        ClockTower.addTotal(getEffectiveChristmasMagic());
    }

    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public void ageUp() {
        age++;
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

    public int getMagicMultiplier() {
        return 1;
    }

    public int getEffectiveChristmasMagic() {
        return christmasMagic * getMagicMultiplier();
    }

    public CharacterState getState() {
        return state;
    }

    public boolean isResting() {
        return state == CharacterState.REST;
    }

    public boolean isActive() {
        return state == CharacterState.ACTIVITY;
    }

    public boolean isExhausted() {
        return tiredness >= MAX_TIREDNESS;
    }

    public boolean isNoisy() {
        return noisy;
    }

    public void resetNoisy() {
        this.noisy = false;
    }

    protected void markNoisy() {
        this.noisy = true;
    }

    protected void leaveCurrentBuilding() {
        if (current != null) {
            current.removeCharacter(this);
            current = null;
        }
        if (this instanceof Workable workable) {
            workable.setWorking(false);
        }
    }

    public void removeFromSimulation() {
        leaveCurrentBuilding();
        decreaseMagic(getChristmasMagic());
    }

    public Building getCurrentBuilding() {
        return current;
    }

    public SimulationEventBus getSimulationEventBus() {
        return eventBus;
    }

    public abstract String getSound();

    public String emitSound() {
        String sound = getSound();
        this.noisy = true;
        logEvent(EventType.INFO, name + " émet un son : « " + sound + " »");
        return sound;
    }

    public String makeSound() {
        return emitSound();
    }

    public boolean moveTo(Building target) {
        if (target == null || target.equals(current)) {
            return false;
        }
        if (!target.canAccept(this)) {
            logEvent(EventType.WARNING, name + " ne peut pas entrer dans " + target.getName()
                    + " : " + target.getRejectionReason(this));
            return false;
        }
        if (current != null) {
            current.removeCharacter(this);
        }
        if (this instanceof Workable workable) {
            workable.setWorking(false);
        }
        target.addCharacter(this);
        this.current = target;
        logEvent(EventType.INFO, name + " s'est déplacé vers " + target.getName());
        return true;
    }

    public boolean move(Building building) {
        return moveTo(building);
    }

    public void rest() {
        if (!isResting()) {
            setState(CharacterState.REST);
        }
        decreaseTiredness(DEFAULT_REST_RECOVERY);
    }

    public void activate() {
        setState(CharacterState.ACTIVITY);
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
            if (this instanceof Workable workable) {
                workable.setWorking(false);
            }
            logEvent(EventType.INFO, name + " est en train de dormir.");
        }
    }

    public void increaseHungriness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.hungriness = Math.min(MAX_HUNGRINESS, this.hungriness + amount);
    }

    public void decreaseHungriness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.hungriness = Math.max(MIN_HUNGRINESS, this.hungriness - amount);
    }

    public void increaseTiredness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.tiredness = Math.min(MAX_TIREDNESS, this.tiredness + amount);
        if (this.tiredness == MAX_TIREDNESS && !isResting()) {
            setState(CharacterState.REST);
            logEvent(EventType.WARNING, name + " est épuisé et passe en repos.");
        }
    }

    public void decreaseTiredness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.tiredness = Math.max(MIN_TIREDNESS, this.tiredness - amount);
    }

    public boolean eat(Food food) {
        if (food == null) {
            return false;
        }
        if (isResting()) {
            logEvent(EventType.WARNING, name + " dort et ne peut pas manger.");
            return false;
        }
        decreaseHungriness(food.getNutritionalValue());
        logEvent(EventType.INFO, name + " mange : " + food.getDisplayName() + ".");
        return true;
    }

    public void increaseMagic(int amount) {
        if (amount <= 0) {
            return;
        }
        addChristmasMagic(amount);
    }

    public void decreaseMagic(int amount) {
        if (amount <= 0) {
            return;
        }
        addChristmasMagic(-amount);
    }

    public void addChristmasMagic(int value) {
        int clamped = Math.clamp(christmasMagic + value, MIN_CHRISTMAS_MAGIC, MAX_CHRISTMAS_MAGIC);
        int delta = clamped - christmasMagic;
        if (delta == 0) {
            return;
        }
        christmasMagic = clamped;
        ClockTower.addTotal(delta * getMagicMultiplier());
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
                ", gender=" + gender +
                ", age=" + age +
                ", hungriness=" + hungriness +
                ", tiredness=" + tiredness +
                ", christmasMagic=" + christmasMagic +
                ", state=" + state +
                '}';
    }
}
