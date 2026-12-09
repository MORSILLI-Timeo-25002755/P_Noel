package fr.timeoms.ui;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

import fr.timeoms.controller.MainController;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.simulation.SimulationEngine;
import fr.timeoms.village.SantaVillage;
import fr.timeoms.village.VillageInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Application JavaFX : charge la fenêtre principale et lance une partie. */
public class SantaVillageApp extends Application {
    private static final String APP_TITLE = "Village du Père Noël";
    private static final double DEFAULT_WIDTH = 1000;
    private static final double DEFAULT_HEIGHT = 650;
    private static final String FXML_PATH = "/fr/timeoms/ui/main.fxml";
    private static final String CSS_PATH = "/fr/timeoms/ui/style.css";

    private SimulationEventBus eventBus;
    private MainController controller;

    /**
     * Affiche la fenêtre principale et démarre la première partie.
     *
     * @param primaryStage fenêtre principale
     * @throws IOException si le fichier FXML ne peut pas être chargé
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        URL fxmlUrl = Objects.requireNonNull(
                getClass().getResource(FXML_PATH),
                "Ressource FXML introuvable : " + FXML_PATH
        );
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        eventBus = new SimulationEventBus();
        controller = loader.getController();
        controller.bindEventBus(eventBus);

        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        URL cssUrl = getClass().getResource(CSS_PATH);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.show();

        controller.showWelcome();
        startNewGame();
    }

    // aussi appele par le bouton "Nouvelle partie" du dialogue de fin
    private void startNewGame() {
        SantaVillage village = VillageInitializer.createDefaultVillage(eventBus);
        SimulationEngine engine = new SimulationEngine(village, VillageInitializer.defaultRules());
        controller.bindSimulation(engine, this::startNewGame);
        eventBus.log(EventType.SIMULATION_STARTED, "Nouvelle partie : " + village.getTotalCharacterCount()
                + " personnages, " + village.getTotalChristmasMagic() + " de magie de Noël.");
    }

    /**
     * Lance l'application JavaFX.
     *
     * @param args arguments de la ligne de commande
     */
    public static void launchApp(String[] args) {
        launch(args);
    }

    /**
     * Lance l'application JavaFX.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        launch(args);
    }
}
