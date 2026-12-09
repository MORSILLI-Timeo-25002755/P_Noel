package fr.timeoms.characters.capabilities;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

/** Capacité d'un personnage à se divertir pour gagner de la magie de Noël. */
public interface Entertainable {
    /** Magie de Noël gagnée à chaque divertissement. */
    int ENTERTAIN_MAGIC_GAIN = 8;
    /** Fatigue ajoutée par un divertissement. */
    int ENTERTAIN_TIREDNESS_COST = 5;
    /** Faim ajoutée par un divertissement. */
    int ENTERTAIN_HUNGRINESS_COST = 5;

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
     * Fait se divertir le personnage : il gagne de la magie de Noël, mais se fatigue et a plus faim.
     *
     * @return {@code true} si l'action a eu lieu, {@code false} si le personnage est au repos ou épuisé
     */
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
