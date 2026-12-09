package fr.timeoms.controller;

import fr.timeoms.simulation.SimulationEngine;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Mode automatique : la Timeline appelle nextTurn() sur le thread JavaFX à intervalle régulier,
 * la fenêtre reste fluide car chaque tour est court et rien ne bloque le thread.
 */
public class SimulationTimeline {
    /** Durée par défaut d'un tour en mode automatique. */
    public static final Duration DEFAULT_TURN_DURATION = Duration.seconds(3);

    private final SimulationEngine engine;
    private final Timeline timeline;
    private boolean pauseOnPlayerTurn;

    /**
     * Crée la minuterie.
     *
     * @param engine le moteur à faire avancer
     * @param turnDuration durée entre deux tours
     */
    public SimulationTimeline(SimulationEngine engine, Duration turnDuration) {
        this.engine = engine;
        this.timeline = new Timeline(new KeyFrame(turnDuration, event -> tick()));
        this.timeline.setCycleCount(Animation.INDEFINITE);
    }

    /**
     * Crée la minuterie avec la durée par défaut.
     *
     * @param engine le moteur à faire avancer
     */
    public SimulationTimeline(SimulationEngine engine) {
        this(engine, DEFAULT_TURN_DURATION);
    }

    private void tick() {
        engine.nextTurn();
        // laisse le joueur jouer son tour avant de relancer
        if (pauseOnPlayerTurn && engine.isPlayerTurn()) {
            pause();
        }
    }

    /** Démarre ou reprend le mode automatique. */
    public void play() {
        timeline.play();
    }

    /** Met le mode automatique en pause. */
    public void pause() {
        timeline.pause();
    }

    /** Arrête le mode automatique. */
    public void stop() {
        timeline.stop();
    }

    /** @return vrai si le mode automatique tourne */
    public boolean isRunning() {
        return timeline.getStatus() == Animation.Status.RUNNING;
    }

    /** @param pauseOnPlayerTurn vrai pour s'arrêter à chaque tour du joueur */
    public void setPauseOnPlayerTurn(boolean pauseOnPlayerTurn) {
        this.pauseOnPlayerTurn = pauseOnPlayerTurn;
    }

    /** @return vrai si la minuterie s'arrête à chaque tour du joueur */
    public boolean isPauseOnPlayerTurn() {
        return pauseOnPlayerTurn;
    }
}
