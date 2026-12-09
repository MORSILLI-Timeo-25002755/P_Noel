package fr.timeoms.controller;

import fr.timeoms.santa.BuildingReport;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// carte d'un batiment sur la carte du village, cliquable pour l'inspecter
/** Carte d'un bâtiment sur la carte du village. */
public class BuildingCard extends VBox {
    private final BuildingReport report;

    /**
     * Crée la carte d'un bâtiment.
     *
     * @param report fiche du bâtiment à afficher
     * @param onSelect action lancée au clic sur la carte
     */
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

    /** @return la fiche du bâtiment affiché */
    public BuildingReport getReport() {
        return report;
    }

    /**
     * Met la carte en surbrillance ou non.
     *
     * @param selected vrai si le bâtiment est sélectionné
     */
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
