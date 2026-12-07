package fr.timeoms.characters.creatures;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;

public class LivingSnowman extends Creature implements FantasticBeing {
    public static final int DEFAULT_INITIAL_MAGIC = 90;
    public static final int MAX_INDOOR_TURNS = 3;
    public static final String SPECIES_SOUND = "Brrr ! Quelle belle neige fraîche !";

    private int indoorTurns;
    private boolean melted;

    public LivingSnowman(String name, Gender gender, int age, int christmasMagic,
                         Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.indoorTurns = 0;
        this.melted = false;
    }

    public LivingSnowman(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    public int getIndoorTurns() {
        return indoorTurns;
    }

    public boolean isMelted() {
        return melted;
    }

    public boolean isAlive() {
        return !melted;
    }

    // Règle spéciale : incrémente le compteur en intérieur, réinitialise en extérieur, fond au-delà de MAX_INDOOR_TURNS
    public boolean onTurnElapsed() {
        if (melted) {
            return false;
        }
        Building current = getCurrentBuilding();
        if (current == null || current.isOpen()) {
            indoorTurns = 0;
            return true;
        }
        indoorTurns++;
        if (indoorTurns > MAX_INDOOR_TURNS) {
            melt();
            return false;
        }
        return true;
    }

    private void melt() {
        melted = true;
        leaveCurrentBuilding();
        decreaseMagic(getChristmasMagic());
        logEvent(EventType.WARNING,
                getName() + " a fondu après être resté trop longtemps en intérieur !");
    }

    @Override
    public boolean moveTo(Building target) {
        if (melted) {
            return false;
        }
        boolean moved = super.moveTo(target);
        if (moved && target.isOpen()) {
            indoorTurns = 0;
        }
        return moved;
    }

    @Override
    public boolean eat(Food food) {
        if (melted) {
            return false;
        }
        return super.eat(food);
    }

    @Override
    public boolean behaveAsFantasticBeing() {
        if (melted) {
            return false;
        }
        return FantasticBeing.super.behaveAsFantasticBeing();
    }
}
