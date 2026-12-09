package fr.timeoms.controller;

import java.util.List;
import java.util.function.Function;

import fr.timeoms.santa.CharacterReport;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

// tableau des personnages, reutilise par le panneau d'inspection et l'onglet "Personnages"
/** Tableau JavaFX qui liste des personnages. */
public class CharacterTable extends TableView<CharacterReport> {

    /**
     * Crée le tableau.
     *
     * @param showLocation vrai pour ajouter la colonne du bâtiment
     */
    public CharacterTable(boolean showLocation) {
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(new javafx.scene.control.Label("Aucun personnage"));
        getColumns().add(textColumn("Nom", CharacterReport::name));
        getColumns().add(textColumn("Espèce", CharacterReport::species));
        getColumns().add(textColumn("Sexe", CharacterReport::gender));
        getColumns().add(textColumn("Âge", r -> String.valueOf(r.age())));
        getColumns().add(textColumn("État", CharacterReport::state));
        getColumns().add(barColumn("Faim", CharacterReport::hungriness, 100));
        getColumns().add(barColumn("Fatigue", CharacterReport::tiredness, 100));
        getColumns().add(barColumn("Magie", CharacterReport::christmasMagic, 1000));
        if (showLocation) {
            getColumns().add(textColumn("Bâtiment", CharacterReport::location));
        }
        getColumns().add(textColumn("Particularités", r -> String.join(", ", r.badges())));
    }

    /**
     * Remplace le contenu du tableau.
     *
     * @param reports fiches des personnages à afficher
     */
    public void show(List<CharacterReport> reports) {
        getItems().setAll(reports);
    }

    private static TableColumn<CharacterReport, String> textColumn(String title,
                                                                   Function<CharacterReport, String> value) {
        TableColumn<CharacterReport, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleObjectProperty<>(value.apply(data.getValue())));
        return column;
    }

    // petite jauge + valeur, plus lisible qu'un nombre seul
    private static TableColumn<CharacterReport, Integer> barColumn(String title,
                                                                   Function<CharacterReport, Integer> value, int max) {
        TableColumn<CharacterReport, Integer> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleObjectProperty<>(value.apply(data.getValue())));
        column.setCellFactory(col -> new TableCell<>() {
            private final ProgressBar bar = new ProgressBar();

            /** Affiche la valeur avec une jauge. */
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                bar.setProgress((double) item / max);
                bar.setPrefWidth(40);
                setContentDisplay(ContentDisplay.LEFT);
                setGraphic(bar);
                setText(String.valueOf(item));
            }
        });
        return column;
    }
}
