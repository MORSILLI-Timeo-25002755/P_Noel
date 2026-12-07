package fr.timeoms.characters.capabilities;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

public interface Entertainable {
    int ENTERTAIN_MAGIC_GAIN = 8;
    int ENTERTAIN_TIREDNESS_COST = 5;
    int ENTERTAIN_HUNGRINESS_COST = 5;

    String getName();
    boolean isResting();
    boolean isExhausted();
    SimulationEventBus getSimulationEventBus();
    void increaseMagic(int amount);
    void increaseTiredness(int amount);
    void increaseHungriness(int amount);

    default boolean entertain() {
        if (isResting() || isExhausted()) {
            if (getSimulationEventBus() != null) {
                getSimulationEventBus().log(EventType.WARNING,
                        getName() + " ne peut pas se divertir en étant au repos ou épuisé.");
            }
            return false;
        }
        increaseMagic(ENTERTAIN_MAGIC_GAIN);
        increaseTiredness(ENTERTAIN_TIREDNESS_COST);
        increaseHungriness(ENTERTAIN_HUNGRINESS_COST);
        if (getSimulationEventBus() != null) {
            getSimulationEventBus().log(EventType.INFO,
                    getName() + " se divertit et gagne " + ENTERTAIN_MAGIC_GAIN + " de magie de Noël.");
        }
        return true;
    }
}
