package fr.timeoms.controller;

import java.io.File;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import fr.timeoms.characters.Character;
import fr.timeoms.events.EventType;
import fr.timeoms.events.ISimulationEvent;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.buildings.Building;
import fr.timeoms.santa.BuildingReport;
import fr.timeoms.santa.ActionResult;
import fr.timeoms.santa.CharacterReport;
import fr.timeoms.santa.SantaClaus;
import fr.timeoms.simulation.GameSummary;
import fr.timeoms.simulation.SimulationEngine;
import fr.timeoms.simulation.VillageStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.TilePane;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

/** Contrôleur de la fenêtre principale : barre de statut, village, personnages, colonie et journal. */
public class MainController {
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    @FXML
    private ListView<SimulationEvent> eventLogListView;
    @FXML
    private ComboBox<EventType> eventFilter;
    @FXML
    private Button exportButton;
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
    @FXML
    private BorderPane colonyPane;

    private final TilePane buildingGrid = new TilePane(12, 12);
    private final InspectionPanel inspectionPanel = new InspectionPanel();
    private final CharacterTable allCharactersTable = new CharacterTable(true);
    private final ColonyView colonyView = new ColonyView();
    private Building selectedBuilding;
    private final ObservableList<SimulationEvent> events = FXCollections.observableArrayList();
    private final FilteredList<SimulationEvent> filteredEvents = new FilteredList<>(events);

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
        colonyPane.setCenter(colonyView);
        inspectionPanel.setOnMaintain(this::onMaintain);
        inspectionPanel.setOnTransfer(this::onTransfer);
        setUpJournal();
    }

    // journal : une couleur par type d'evenement et un filtre (null = tout afficher)
    private void setUpJournal() {
        eventLogListView.setItems(filteredEvents);
        eventLogListView.setCellFactory(list -> new ListCell<>() {
            /** Affiche l'événement du journal avec son heure et sa couleur. */
            @Override
            protected void updateItem(SimulationEvent event, boolean empty) {
                super.updateItem(event, empty);
                getStyleClass().removeIf(style -> style.startsWith("event-"));
                if (empty || event == null) {
                    setText(null);
                    return;
                }
                setText("[" + TIME_FORMATTER.format(event.timestamp()) + "] "
                        + event.type().getDisplayName() + " : " + event.message());
                getStyleClass().add("event-" + event.type().name().toLowerCase());
            }
        });
        eventFilter.getItems().add(null);
        eventFilter.getItems().addAll(EventType.values());
        eventFilter.setConverter(new StringConverter<>() {
            /**
             * @param type type d'événement, ou {@code null} pour tout afficher
             * @return le texte du filtre
             */
            @Override
            public String toString(EventType type) {
                return type == null ? "Tous les événements" : type.getDisplayName();
            }

            /**
             * @param text texte saisi (non utilisé)
             * @return toujours {@code null}
             */
            @Override
            public EventType fromString(String text) {
                return null;
            }
        });
        eventFilter.getSelectionModel().selectFirst();
        eventFilter.valueProperty().addListener((obs, old, type) ->
                filteredEvents.setPredicate(event -> type == null || event.type() == type));
    }

    /**
     * Branche le journal sur un bus d'événements et débranche l'ancien.
     *
     * @param eventBus nouveau bus d'événements
     */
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
    /**
     * Branche une nouvelle partie sur la fenêtre.
     *
     * @param engine moteur de la nouvelle partie
     * @param onNewGame action lancée par le bouton « Nouvelle partie »
     */
    public void bindSimulation(SimulationEngine engine, Runnable onNewGame) {
        if (timeline != null) {
            timeline.stop();
        }
        this.engine = engine;
        this.onNewGame = onNewGame;
        this.timeline = new SimulationTimeline(engine);
        engine.addTurnListener(e -> onTurnEnded());

        events.clear();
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
    /** Met à jour la barre de statut et la carte du village. */
    public void refreshStatus() {
        VillageStatus status = engine.getStatus();
        clockLabel.setText("Tour " + status.turn() + " · " + status.clock());
        seasonBadge.setVisible(status.matingSeason());
        magicLabel.setText("Magie de Noël : " + status.totalMagic() + magicTrend()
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
            inspectionPanel.show(santa().examineBuilding(selectedBuilding));
            inspectionPanel.setMaintenanceRefusal(engine.isGameOver()
                    ? "La partie est terminée" : santa().getMaintenanceRefusal(selectedBuilding));
        }
        allCharactersTable.show(engine.getVillage().getAllCharacters().stream().map(CharacterReport::of).toList());
        colonyView.refresh(engine.getVillage().getLycanthropeColony(), engine.getClock().isMatingSeason());
    }

    // ecart avec le tour d'avant, lu dans l'historique du moteur
    private String magicTrend() {
        Integer previous = engine.getMagicHistory().previous();
        if (previous == null) {
            return "";
        }
        int delta = engine.getMagicHistory().latest() - previous;
        return delta >= 0 ? " (+" + delta + ")" : " (" + delta + ")";
    }

    @FXML
    private void onExportJournal() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exporter le journal");
        chooser.setInitialFileName("journal-village.txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Texte", "*.txt"));
        File file = chooser.showSaveDialog(eventLogListView.getScene().getWindow());
        if (file == null) {
            return;
        }
        // la copie du journal se fait ici, sur le thread JavaFX, avant de passer la main au thread d'export
        JournalExportTask task = new JournalExportTask(events, file.toPath());
        // grise le bouton pendant l'export, le bind est refait a chaque nouvel export
        exportButton.disableProperty().bind(task.runningProperty());
        task.setOnSucceeded(e -> showInfo("Journal exporté", "Journal enregistré dans " + task.getValue()));
        task.setOnFailed(e -> showError("Export impossible", task.getException().getMessage()));
        task.startInBackground();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.show();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.show();
    }

    private SantaClaus santa() {
        return engine.getVillage().getSantaClaus();
    }

    private void onMaintain() {
        if (selectedBuilding == null || engine.isGameOver()) {
            return;
        }
        ActionResult result = santa().requestMaintenance(selectedBuilding);
        inspectionPanel.setFeedback(result.message(), result.success());
        afterSantaAction();
    }

    private void onTransfer() {
        CharacterReport selected = inspectionPanel.getSelectedCharacter();
        if (selected == null || engine.isGameOver()) {
            return;
        }
        Character character = selected.character();
        Building source = character.getCurrentBuilding();
        new TransferDialog(santa(), character, engine.getVillage().getBuildings()).showAndWait()
                .ifPresent(target -> {
                    ActionResult result = santa().transferCharacter(character, source, target);
                    inspectionPanel.setFeedback(result.message(), result.success());
                    afterSantaAction();
                });
    }

    // l'action peut faire basculer la partie : le moteur verifie, la vue se met a jour
    private void afterSantaAction() {
        engine.afterPlayerAction();
        refreshStatus();
        if (engine.isGameOver()) {
            showGameOver();
        }
    }

    private void selectBuilding(Building building) {
        selectedBuilding = building;
        refreshVillage();
    }

    /** Affiche la fenêtre de bienvenue et attend qu'elle soit fermée. */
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
        if (Platform.isFxApplicationThread()) {
            addToLog(event);
        } else {
            Platform.runLater(() -> addToLog(event));
        }
    }

    private void addToLog(SimulationEvent event) {
        events.add(event);
        eventLogListView.scrollTo(filteredEvents.size() - 1);
    }
}
