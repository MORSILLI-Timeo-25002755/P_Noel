package fr.timeoms.controller;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import fr.timeoms.events.ISimulationEvent;
import fr.timeoms.events.SimulationEvent;
import fr.timeoms.events.SimulationEventBus;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class MainController {
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    @FXML
    private ListView<String> eventLogListView;

    private SimulationEventBus eventBus;
    private ISimulationEvent listener;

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

    private void onSimulationEvent(SimulationEvent event) {
        String formatted = "[" + TIME_FORMATTER.format(event.timestamp()) + "] "
                + event.type() + " : " + event.message();
        if (Platform.isFxApplicationThread()) {
            eventLogListView.getItems().add(formatted);
        } else {
            Platform.runLater(() -> eventLogListView.getItems().add(formatted));
        }
    }
}
