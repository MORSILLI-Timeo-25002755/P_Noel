package fr.timeoms.characters.capabilities;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public interface Workable {
    int WORK_MAGIC_GAIN = 10;
    int WORK_TIREDNESS_COST = 10;
    int WORK_HUNGRINESS_COST = 5;

    String getName();
    boolean isResting();
    boolean isExhausted();
    SimulationEventBus getSimulationEventBus();
    void increaseMagic(int amount);
    void increaseTiredness(int amount);
    void increaseHungriness(int amount);

    boolean isWorking();
    void setWorking(boolean working);

    Building getWorkLocation();
    void setWorkLocation(Building workLocation);

    default boolean work() {
        if (isResting() || isExhausted()) {
            setWorking(false);
            if (getSimulationEventBus() != null) {
                getSimulationEventBus().log(EventType.WARNING,
                        getName() + " ne peut pas travailler en étant au repos ou épuisé.");
            }
            return false;
        }
        setWorking(true);
        increaseMagic(WORK_MAGIC_GAIN);
        increaseTiredness(WORK_TIREDNESS_COST);
        increaseHungriness(WORK_HUNGRINESS_COST);
        if (getSimulationEventBus() != null) {
            getSimulationEventBus().log(EventType.INFO,
                    getName() + " travaille et gagne " + WORK_MAGIC_GAIN + " de magie de Noël.");
        }
        return true;
    }
}
