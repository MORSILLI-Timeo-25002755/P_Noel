package fr.timeoms.ui;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

import fr.timeoms.controller.MainController;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SantaVillageApp extends Application {
    private static final String APP_TITLE = "Village du Père Noël";
    private static final double DEFAULT_WIDTH = 900;
    private static final double DEFAULT_HEIGHT = 600;
    private static final String FXML_PATH = "/fr/timeoms/ui/main.fxml";
    private static final String CSS_PATH = "/fr/timeoms/ui/style.css";

    @Override
    public void start(Stage primaryStage) throws IOException {
        URL fxmlUrl = Objects.requireNonNull(
                getClass().getResource(FXML_PATH),
                "Ressource FXML introuvable : " + FXML_PATH
        );
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        SimulationEventBus eventBus = new SimulationEventBus();
        MainController controller = loader.getController();
        controller.bindEventBus(eventBus);

        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        URL cssUrl = getClass().getResource(CSS_PATH);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.show();

        eventBus.log(EventType.SIMULATION_STARTED, "Application JavaFX démarrée.");
    }

    public static void launchApp(String[] args) {
        launch(args);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
