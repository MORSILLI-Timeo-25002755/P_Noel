package fr.timeoms.controller;

import java.util.List;
import java.util.Map;

import fr.timeoms.foods.Food;
import fr.timeoms.santa.BuildingReport;
import fr.timeoms.santa.CharacterReport;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// panneau "Examiner un batiment" : occupants ou stocks de la reserve selectionnee
public class InspectionPanel extends VBox {
    private final Label title = new Label("Cliquez sur un bâtiment pour l'examiner");
    private final Label summary = new Label();
    private final CharacterTable occupants = new CharacterTable(false);
    private final GridPane stocks = new GridPane();
    private BuildingReport current;

    public InspectionPanel() {
        getStyleClass().add("inspection-panel");
        setSpacing(8);
        setPadding(new Insets(12));
        setPrefWidth(560);
        title.getStyleClass().add("panel-title");
        summary.getStyleClass().add("card-text");
        summary.setWrapText(true);
        stocks.setHgap(10);
        stocks.setVgap(6);
        VBox.setVgrow(occupants, Priority.ALWAYS);
        getChildren().addAll(title, summary);
    }

    public void show(BuildingReport report) {
        current = report;
        title.setText(report.name() + " · " + report.typeLabel());
        summary.setText((report.open() ? "Ouvert" : "Fermé") + "  ·  " + report.area() + " m²  ·  propreté : "
                + report.cleanlinessLabel()
                + (report.isStorage() ? "" : "  ·  " + report.occupants() + " / " + report.capacity() + " occupants")
                + (report.details().isEmpty() ? "" : "\n" + report.details()));
        getChildren().setAll(title, summary);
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

    public BuildingReport getCurrent() {
        return current;
    }

    public CharacterTable getOccupantsTable() {
        return occupants;
    }

    public List<CharacterReport> getSelectedCharacters() {
        return occupants.getSelectionModel().getSelectedItems();
    }
}
