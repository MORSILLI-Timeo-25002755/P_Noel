package fr.timeoms.controller;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import fr.timeoms.events.ISimulationEvent;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.buildings.Building;
import fr.timeoms.santa.BuildingReport;
import fr.timeoms.santa.CharacterReport;
import fr.timeoms.simulation.GameSummary;
import fr.timeoms.simulation.SimulationEngine;
import fr.timeoms.simulation.VillageStatus;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.TilePane;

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
    private Label seasonBadge;
    @FXML
    private Label magicLabel;
    @FXML
    private ProgressBar magicBar;
    @FXML
    private Label charactersLabel;
    @FXML
    private Label areaLabel;
    @FXML
    private Label actionsLabel;
    @FXML
    private BorderPane villagePane;
    @FXML
    private BorderPane charactersPane;

    private final TilePane buildingGrid = new TilePane(12, 12);
    private final InspectionPanel inspectionPanel = new InspectionPanel();
    private final CharacterTable allCharactersTable = new CharacterTable(true);
    private Building selectedBuilding;

    private SimulationEventBus eventBus;
    private ISimulationEvent listener;
    private SimulationEngine engine;
    private SimulationTimeline timeline;
    private Runnable onNewGame;

    @FXML
    private void initialize() {
        buildingGrid.setPadding(new javafx.geometry.Insets(12));
        buildingGrid.getStyleClass().add("building-grid");
        ScrollPane scroll = new ScrollPane(buildingGrid);
        scroll.setFitToWidth(true);
        villagePane.setCenter(scroll);
        villagePane.setRight(inspectionPanel);
        charactersPane.setCenter(allCharactersTable);
    }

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
        selectedBuilding = null;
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

    // aussi appele apres chaque action du Pere Noel pour garder la barre a jour
    public void refreshStatus() {
        VillageStatus status = engine.getStatus();
        clockLabel.setText("Tour " + status.turn() + " · " + status.clock());
        seasonBadge.setVisible(status.matingSeason());
        magicLabel.setText("Magie de Noël : " + status.totalMagic()
                + "   (défaite " + status.defeatThreshold() + " · tournée " + status.victoryThreshold() + ")");
        magicBar.setProgress(status.magicProgress());
        magicBar.getStyleClass().remove("critical");
        if (status.isMagicCritical()) {
            magicBar.getStyleClass().add("critical");
        }
        charactersLabel.setText("Personnages : " + status.characters() + " / " + status.maxCapacity());
        areaLabel.setText("Superficie : " + status.usedArea() + " / " + status.maxArea() + " m²");
        actionsLabel.setText("Actions du Père Noël : " + status.remainingActions() + " / " + status.maxActions());
        refreshVillage();
    }

    // reconstruit la carte a chaque tour : une vingtaine de cartes, c'est instantane
    private void refreshVillage() {
        buildingGrid.getChildren().clear();
        for (Building building : engine.getVillage().getBuildings()) {
            BuildingReport report = engine.getVillage().getSantaClaus().examineBuilding(building);
            BuildingCard card = new BuildingCard(report, () -> selectBuilding(building));
            card.setSelected(building == selectedBuilding);
            buildingGrid.getChildren().add(card);
        }
        if (selectedBuilding != null) {
            inspectionPanel.show(engine.getVillage().getSantaClaus().examineBuilding(selectedBuilding));
        }
        allCharactersTable.show(engine.getVillage().getAllCharacters().stream().map(CharacterReport::of).toList());
    }

    private void selectBuilding(Building building) {
        selectedBuilding = building;
        refreshVillage();
    }

    public void showWelcome() {
        Alert welcome = new Alert(Alert.AlertType.INFORMATION);
        welcome.setTitle("Village du Père Noël");
        welcome.setHeaderText("Bienvenue au village du Père Noël !");
        welcome.setContentText("Faites monter la magie de Noël jusqu'au seuil de la tournée avant qu'elle ne s'éteigne."
                + "\n\nÀ chaque intervalle, le village vit tout seul, puis le Père Noël dispose de quelques actions :"
                + " examiner, entretenir et transférer des personnages.");
        welcome.getButtonTypes().setAll(new ButtonType("Nouvelle partie"));
        welcome.showAndWait();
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
