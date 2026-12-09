package fr.timeoms.controller;

import java.util.List;
import java.util.function.Function;

import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.colony.LycanthropeColony;
import fr.timeoms.colony.PackReport;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// onglet Colonie (#31) : meutes classees par force, couple alpha, hierarchie et solitaires
/** Vue JavaFX de la colonie de lycanthropes. */
public class ColonyView extends BorderPane {
    private final Label summaryLabel = new Label();
    private final Label seasonLabel = new Label("Saison des amours");
    private final ListView<PackReport> packList = new ListView<>();
    private final Label packTitle = new Label("Sélectionnez une meute");
    private final Label alphaMaleLabel = new Label();
    private final Label alphaFemaleLabel = new Label();
    private final TableView<Lycanthrope> membersTable = lycanthropeTable("Aucune meute sélectionnée");
    private final TableView<Lycanthrope> solitariesTable = lycanthropeTable("Aucun solitaire");

    /** Construit l'onglet vide. */
    public ColonyView() {
        setPadding(new Insets(12));
        summaryLabel.getStyleClass().add("panel-title");
        seasonLabel.getStyleClass().add("season-badge");
        HBox header = new HBox(12, summaryLabel, seasonLabel);
        header.setPadding(new Insets(0, 0, 10, 0));
        setTop(header);

        packList.setPrefWidth(260);
        packList.getStyleClass().add("colony-packs");
        packList.setPlaceholder(new Label("Aucune meute"));
        packList.setCellFactory(list -> new ListCell<>() {
            /** Affiche le nom, la taille et la force de la meute. */
            @Override
            protected void updateItem(PackReport report, boolean empty) {
                super.updateItem(report, empty);
                setText(empty || report == null ? null
                        : report.name() + "  (" + report.size() + " loups, force " + report.totalStrength()
                        + ")\n" + report.enclosure());
            }
        });
        packList.getSelectionModel().selectedItemProperty().addListener((obs, old, report) -> showPack(report));
        setLeft(packList);

        packTitle.getStyleClass().add("panel-title");
        Label solitariesTitle = new Label("Solitaires");
        solitariesTitle.getStyleClass().add("panel-title");
        VBox.setVgrow(membersTable, Priority.ALWAYS);
        solitariesTable.setPrefHeight(150);
        VBox details = new VBox(8, packTitle, alphaMaleLabel, alphaFemaleLabel, membersTable,
                solitariesTitle, solitariesTable);
        details.setPadding(new Insets(0, 0, 0, 12));
        alphaMaleLabel.getStyleClass().add("status-label");
        alphaFemaleLabel.getStyleClass().add("status-label");
        setCenter(details);
    }

    // appele a chaque tour : on garde la meute selectionnee si elle existe encore
    /**
     * Met à jour l'onglet avec l'état actuel de la colonie.
     *
     * @param colony la colonie de lycanthropes
     * @param matingSeason vrai pendant la saison des amours
     */
    public void refresh(LycanthropeColony colony, boolean matingSeason) {
        String selected = packList.getSelectionModel().getSelectedItem() == null
                ? null : packList.getSelectionModel().getSelectedItem().name();
        List<PackReport> reports = colony.getPackReports();
        List<Lycanthrope> solitaries = colony.getSolitaries();

        summaryLabel.setText("Colonie : " + reports.size() + " meute(s), " + solitaries.size() + " solitaire(s)");
        seasonLabel.setVisible(matingSeason);
        packList.getItems().setAll(reports);
        solitariesTable.getItems().setAll(solitaries);

        PackReport toSelect = reports.stream().filter(r -> r.name().equals(selected)).findFirst()
                .orElse(reports.isEmpty() ? null : reports.get(0));
        if (toSelect == null) {
            showPack(null);
        } else {
            packList.getSelectionModel().select(toSelect);
        }
    }

    private void showPack(PackReport report) {
        if (report == null) {
            packTitle.setText("Sélectionnez une meute");
            alphaMaleLabel.setText("");
            alphaFemaleLabel.setText("");
            membersTable.getItems().clear();
            return;
        }
        packTitle.setText(report.name() + " · " + report.enclosure());
        alphaMaleLabel.setText("Mâle α : " + report.alphaMale());
        alphaFemaleLabel.setText("Femelle α : " + report.alphaFemale());
        membersTable.getItems().setAll(report.members());
    }

    private static TableView<Lycanthrope> lycanthropeTable(String placeholder) {
        TableView<Lycanthrope> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label(placeholder));
        // un solitaire n'a pas de rang
        table.getColumns().add(column("Rang", l -> l.getRank() == null ? "-" : String.valueOf(l.getRank().getSymbol())));
        table.getColumns().add(column("Nom", Lycanthrope::getName));
        table.getColumns().add(column("Sexe", l -> l.getGender().getDisplayName()));
        table.getColumns().add(column("Âge", l -> l.getAgeCategory().getDisplayName() + " (" + l.getAge() + ")"));
        table.getColumns().add(column("Force", l -> String.valueOf(l.getStrength())));
        table.getColumns().add(column("Niveau", l -> String.valueOf(l.getLevel())));
        table.getColumns().add(column("Forme", l -> l.isHumanForm() ? "humaine" : "loup"));
        return table;
    }

    private static TableColumn<Lycanthrope, String> column(String title, Function<Lycanthrope, String> value) {
        TableColumn<Lycanthrope, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleObjectProperty<>(value.apply(data.getValue())));
        return column;
    }
}
