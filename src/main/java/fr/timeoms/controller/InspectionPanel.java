package fr.timeoms.controller;

import java.util.Map;

import fr.timeoms.foods.Food;
import fr.timeoms.santa.BuildingReport;
import fr.timeoms.santa.CharacterReport;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// panneau "Examiner un batiment" : occupants ou stocks de la reserve selectionnee
/** Panneau JavaFX d'inspection d'un bâtiment. */
public class InspectionPanel extends VBox {
    private final Label title = new Label("Cliquez sur un bâtiment pour l'examiner");
    private final Label summary = new Label();
    private final CharacterTable occupants = new CharacterTable(false);
    private final GridPane stocks = new GridPane();
    private final Button maintainButton = new Button("Entretenir ce bâtiment (1 action)");
    private final Button transferButton = new Button("Transférer… (1 action)");
    // un bouton desactive n'affiche pas d'infobulle, on la pose donc sur son conteneur
    private final StackPane maintainHolder = new StackPane(maintainButton);
    private final Tooltip maintainTooltip = new Tooltip();
    private final Label feedback = new Label();
    private final HBox actions = new HBox(8, maintainHolder, transferButton);
    private BuildingReport current;

    /** Construit le panneau vide. */
    public InspectionPanel() {
        getStyleClass().add("inspection-panel");
        setSpacing(8);
        setPadding(new Insets(12));
        setPrefWidth(680);
        title.getStyleClass().add("panel-title");
        summary.getStyleClass().add("card-text");
        summary.setWrapText(true);
        stocks.setHgap(10);
        stocks.setVgap(6);
        VBox.setVgrow(occupants, Priority.ALWAYS);
        feedback.getStyleClass().add("feedback-label");
        feedback.setWrapText(true);
        transferButton.disableProperty().bind(occupants.getSelectionModel().selectedItemProperty().isNull());
        getChildren().addAll(title, summary);
    }

    /** @param action lancée au clic sur le bouton d'entretien */
    public void setOnMaintain(Runnable action) {
        maintainButton.setOnAction(event -> action.run());
    }

    /** @param action lancée au clic sur le bouton de transfert */
    public void setOnTransfer(Runnable action) {
        transferButton.setOnAction(event -> action.run());
    }

    // refusal null = entretien possible, sinon le bouton est grise et l'infobulle explique pourquoi
    /**
     * Active ou grise le bouton d'entretien.
     *
     * @param refusal raison du refus, ou {@code null} si l'entretien est possible
     */
    public void setMaintenanceRefusal(String refusal) {
        maintainButton.setDisable(refusal != null);
        if (refusal == null) {
            Tooltip.uninstall(maintainHolder, maintainTooltip);
        } else {
            maintainTooltip.setText(refusal);
            Tooltip.install(maintainHolder, maintainTooltip);
        }
    }

    /**
     * Affiche le résultat de la dernière action du Père Noël.
     *
     * @param message texte à afficher
     * @param success vrai pour un succès, faux pour un échec
     */
    public void setFeedback(String message, boolean success) {
        feedback.setText(message);
        feedback.getStyleClass().removeAll("feedback-ok", "feedback-ko");
        feedback.getStyleClass().add(success ? "feedback-ok" : "feedback-ko");
    }

    /**
     * Affiche la fiche d'un bâtiment.
     *
     * @param report fiche du bâtiment à examiner
     */
    public void show(BuildingReport report) {
        title.setText(report.name() + " · " + report.typeLabel());
        summary.setText((report.open() ? "Ouvert" : "Fermé") + "  ·  " + report.area() + " m²  ·  propreté : "
                + report.cleanlinessLabel()
                + (report.isStorage() ? "" : "  ·  " + report.occupants() + " / " + report.capacity() + " occupants")
                + (report.details().isEmpty() ? "" : "\n" + report.details()));
        if (current == null || current.building() != report.building()) {
            feedback.setText("");
        }
        current = report;
        getChildren().setAll(title, summary, actions, feedback);
        transferButton.setVisible(!report.isStorage());
        if (report.isStorage()) {
            fillStocks(report.stocks(), report.maxStockPerFood());
            getChildren().add(stocks);
        } else {
            occupants.show(report.characters().stream().map(CharacterReport::of).toList());
            getChildren().add(occupants);
        }
    }

    private void fillStocks(Map<Food, Integer> foodStocks, int max) {
        stocks.getChildren().clear();
        int row = 0;
        for (Food food : Food.values()) {
            int quantity = foodStocks.getOrDefault(food, 0);
            Label name = new Label(food.getDisplayName());
            name.getStyleClass().add("card-text");
            ProgressBar bar = new ProgressBar(max == 0 ? 0 : (double) quantity / max);
            bar.setPrefWidth(180);
            Label value = new Label(quantity + " / " + max);
            value.getStyleClass().add("card-text");
            stocks.addRow(row++, name, bar, value);
        }
    }

    /** @return la fiche du bâtiment affiché, ou {@code null} s'il n'y en a pas */
    public BuildingReport getCurrent() {
        return current;
    }

    /** @return le tableau des occupants */
    public CharacterTable getOccupantsTable() {
        return occupants;
    }

    /** @return l'occupant sélectionné, ou {@code null} s'il n'y en a pas */
    public CharacterReport getSelectedCharacter() {
        return occupants.getSelectionModel().getSelectedItem();
    }
}
