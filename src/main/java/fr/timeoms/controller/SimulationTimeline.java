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
    public static final Duration DEFAULT_TURN_DURATION = Duration.seconds(3);

    private final SimulationEngine engine;
    private final Timeline timeline;
    private boolean pauseOnPlayerTurn;

    public SimulationTimeline(SimulationEngine engine, Duration turnDuration) {
        this.engine = engine;
        this.timeline = new Timeline(new KeyFrame(turnDuration, event -> tick()));
        this.timeline.setCycleCount(Animation.INDEFINITE);
    }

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

    public void play() {
        timeline.play();
    }

    public void pause() {
        timeline.pause();
    }

    public void stop() {
        timeline.stop();
    }

    public boolean isRunning() {
        return timeline.getStatus() == Animation.Status.RUNNING;
    }

    public void setPauseOnPlayerTurn(boolean pauseOnPlayerTurn) {
        this.pauseOnPlayerTurn = pauseOnPlayerTurn;
    }

    public boolean isPauseOnPlayerTurn() {
        return pauseOnPlayerTurn;
    }
}
