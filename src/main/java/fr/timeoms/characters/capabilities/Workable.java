package fr.timeoms.characters.capabilities;

import fr.timeoms.buildings.Building;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

/** Capacité d'un personnage à travailler dans un bâtiment pour gagner de la magie de Noël. */
public interface Workable {
    /** Magie de Noël gagnée à chaque tour de travail. */
    int WORK_MAGIC_GAIN = 10;
    /** Fatigue ajoutée par un tour de travail. */
    int WORK_TIREDNESS_COST = 10;
    /** Faim ajoutée par un tour de travail. */
    int WORK_HUNGRINESS_COST = 5;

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

    /** @return {@code true} si le personnage est en train de travailler */
    boolean isWorking();
    /** @param working {@code true} si le personnage se met au travail */
    void setWorking(boolean working);

    /** @return le bâtiment où travaille le personnage */
    Building getWorkLocation();
    /** @param workLocation le nouveau lieu de travail */
    void setWorkLocation(Building workLocation);

    /**
     * Fait travailler le personnage : il gagne de la magie de Noël, mais se fatigue et a plus faim.
     *
     * @return {@code true} s'il a travaillé, {@code false} s'il est au repos ou épuisé (il arrête alors de travailler)
     */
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
