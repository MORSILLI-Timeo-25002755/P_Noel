package fr.timeoms.characters.capabilities;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

/** Capacité d'un personnage à agir en être fantastique pour gagner de la magie de Noël. */
public interface FantasticBeing {
    /** Magie de Noël gagnée à chaque action d'être fantastique. */
    int FANTASTIC_MAGIC_GAIN = 12;
    /** Fatigue ajoutée par une action d'être fantastique. */
    int FANTASTIC_TIREDNESS_COST = 5;
    /** Faim ajoutée par une action d'être fantastique. */
    int FANTASTIC_HUNGRINESS_COST = 5;

    /** @return le nom du personnage */
    String getName();
    /** @return {@code true} si le personnage est au repos */
    boolean isResting();
    /** @return {@code true} si le personnage est épuisé */
    boolean isExhausted();
    /** @return le bus d'événements du journal, ou {@code null} */
    SimulationEventBus getSimulationEventBus();
    /**
     * Augmente la magie de Noël du personnage.
     *
     * @param amount points de magie à ajouter
     */
    void increaseMagic(int amount);
    /**
     * Augmente la fatigue du personnage.
     *
     * @param amount points de fatigue à ajouter
     */
    void increaseTiredness(int amount);
    /**
     * Augmente la faim du personnage.
     *
     * @param amount points de faim à ajouter
     */
    void increaseHungriness(int amount);

    /**
     * Fait agir le personnage en être fantastique : il gagne de la magie de Noël, mais se fatigue et a plus faim.
     *
     * @return {@code true} si l'action a eu lieu, {@code false} si le personnage est au repos ou épuisé
     */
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
