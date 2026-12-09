package fr.timeoms.controller;

import fr.timeoms.santa.BuildingReport;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// carte d'un batiment sur la carte du village, cliquable pour l'inspecter
public class BuildingCard extends VBox {
    private final BuildingReport report;

    public BuildingCard(BuildingReport report, Runnable onSelect) {
        this.report = report;
        getStyleClass().add("building-card");
        setSpacing(4);
        setPrefWidth(200);

        Label name = new Label(report.name());
        name.getStyleClass().add("card-title");
        Label type = new Label(report.typeLabel());
        type.getStyleClass().add("card-subtitle");

        Label openBadge = new Label(report.open() ? "Ouvert" : "Fermé");
        openBadge.getStyleClass().addAll("badge", report.open() ? "badge-open" : "badge-closed");
        Label cleanBadge = new Label(report.cleanlinessLabel());
        cleanBadge.getStyleClass().addAll("badge", cleanlinessStyle(report));
        HBox badges = new HBox(6, openBadge, cleanBadge);

        String occupancy = report.isStorage()
                ? "Stock : " + report.stocks().values().stream().mapToInt(Integer::intValue).sum()
                : "Occupants : " + report.occupants() + " / " + report.capacity();
        Label occupants = new Label(occupancy + "   ·   " + report.area() + " m²");
        occupants.getStyleClass().add("card-text");

        getChildren().addAll(name, type, badges, occupants);
        if (!report.details().isEmpty()) {
            Label details = new Label(report.details());
            details.getStyleClass().add("card-text");
            details.setWrapText(true);
            getChildren().add(details);
        }
        setOnMouseClicked(event -> onSelect.run());
    }

    public BuildingReport getReport() {
        return report;
    }

    public void setSelected(boolean selected) {
        getStyleClass().remove("selected");
        if (selected) {
            getStyleClass().add("selected");
        }
    }

    private static String cleanlinessStyle(BuildingReport report) {
        if (!report.maintainable()) {
            return "badge-neutral";
        }
        return switch (report.cleanliness()) {
            case GOOD -> "badge-good";
            case OK -> "badge-ok";
            case BAD -> "badge-bad";
        };
    }
}
