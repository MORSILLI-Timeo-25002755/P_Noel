package fr.timeoms.controller;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import fr.timeoms.events.ISimulationEvent;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.santa.SantaClaus;
import fr.timeoms.simulation.GameSummary;
import fr.timeoms.simulation.SimulationEngine;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;

public class MainController {
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    @FXML
    private ListView<String> eventLogListView;
    @FXML
    private Button nextTurnButton;
    @FXML
    private ToggleButton autoPlayButton;
    @FXML
    private Label clockLabel;
    @FXML
    private Label magicLabel;
    @FXML
    private Label actionsLabel;

    private SimulationEventBus eventBus;
    private ISimulationEvent listener;
    private SimulationEngine engine;
    private SimulationTimeline timeline;
    private Runnable onNewGame;

    public void bindEventBus(SimulationEventBus eventBus) {
        if (this.eventBus != null && this.listener != null) {
            this.eventBus.unsubscribe(this.listener);
        }
        this.eventBus = eventBus;
        if (eventBus == null) {
            return;
        }
        this.listener = this::onSimulationEvent;
        eventBus.subscribe(this.listener);
    }

    // branche une nouvelle partie, onNewGame est rappele par le bouton "Nouvelle partie"
    public void bindSimulation(SimulationEngine engine, Runnable onNewGame) {
        if (timeline != null) {
            timeline.stop();
        }
        this.engine = engine;
        this.onNewGame = onNewGame;
        this.timeline = new SimulationTimeline(engine);
        engine.addTurnListener(e -> onTurnEnded());

        eventLogListView.getItems().clear();
        nextTurnButton.setDisable(false);
        autoPlayButton.setDisable(false);
        autoPlayButton.setSelected(false);
        refreshStatus();
    }

    @FXML
    private void onNextTurn() {
        if (engine != null) {
            engine.nextTurn();
        }
    }

    @FXML
    private void onToggleAutoPlay() {
        if (timeline == null) {
            return;
        }
        if (autoPlayButton.isSelected()) {
            timeline.play();
        } else {
            timeline.pause();
        }
    }

    private void onTurnEnded() {
        refreshStatus();
        if (engine.isGameOver()) {
            showGameOver();
        }
    }

    private void refreshStatus() {
        SantaClaus santa = engine.getVillage().getSantaClaus();
        clockLabel.setText(engine.getClock().getFormattedTime());
        magicLabel.setText("Magie : " + engine.getVillage().getTotalChristmasMagic()
                + " (victoire " + engine.getRules().victoryMagicThreshold()
                + " / défaite " + engine.getRules().defeatMagicThreshold() + ")");
        actionsLabel.setText("Actions : " + santa.getRemainingActions() + "/" + santa.getMaxActionsPerTurn());
    }

    private void showGameOver() {
        timeline.stop();
        autoPlayButton.setSelected(false);
        autoPlayButton.setDisable(true);
        nextTurnButton.setDisable(true);

        GameSummary summary = engine.getSummary();
        ButtonType newGame = new ButtonType("Nouvelle partie");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fin de partie");
        alert.setHeaderText(summary.state().getDisplayName());
        alert.setContentText("Tours joués : " + summary.turns()
                + "\n" + summary.villageTime()
                + "\nMagie de Noël totale : " + summary.totalChristmasMagic()
                + "\nPersonnages restants : " + summary.characterCount()
                + "\nRencontres funèbres : " + summary.grimEncounters());
        alert.getButtonTypes().setAll(newGame, ButtonType.CLOSE);

        // showAndWait est interdit pendant une animation (Timeline), on le decale sur la file JavaFX
        Platform.runLater(() -> alert.showAndWait()
                .filter(button -> button == newGame)
                .ifPresent(button -> onNewGame.run()));
    }

    private void onSimulationEvent(SimulationEvent event) {
        String formatted = "[" + TIME_FORMATTER.format(event.timestamp()) + "] "
                + event.type() + " : " + event.message();
        if (Platform.isFxApplicationThread()) {
            addToLog(formatted);
        } else {
            Platform.runLater(() -> addToLog(formatted));
        }
    }

    private void addToLog(String line) {
        eventLogListView.getItems().add(line);
        eventLogListView.scrollTo(eventLogListView.getItems().size() - 1);
    }
}
