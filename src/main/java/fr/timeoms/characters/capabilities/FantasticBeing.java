package fr.timeoms.characters.capabilities;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public interface FantasticBeing {
    int FANTASTIC_MAGIC_GAIN = 12;
    int FANTASTIC_TIREDNESS_COST = 5;
    int FANTASTIC_HUNGRINESS_COST = 5;

    String getName();
    boolean isResting();
    boolean isExhausted();
    SimulationEventBus getSimulationEventBus();
    void increaseMagic(int amount);
    void increaseTiredness(int amount);
    void increaseHungriness(int amount);

    default boolean behaveAsFantasticBeing() {
        if (isResting() || isExhausted()) {
            if (getSimulationEventBus() != null) {
                getSimulationEventBus().log(EventType.WARNING,
                        getName() + " ne peut pas agir en être fantastique en étant au repos ou épuisé.");
            }
            return false;
        }
        increaseMagic(FANTASTIC_MAGIC_GAIN);
        increaseTiredness(FANTASTIC_TIREDNESS_COST);
        increaseHungriness(FANTASTIC_HUNGRINESS_COST);
        if (getSimulationEventBus() != null) {
            getSimulationEventBus().log(EventType.INFO,
                    getName() + " se comporte en être fantastique et gagne "
                            + FANTASTIC_MAGIC_GAIN + " de magie de Noël.");
        }
        return true;
    }
}
