package fr.timeoms.controller;

import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Character;
import fr.timeoms.santa.SantaClaus;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

// choix du batiment d'arrivee : les refus sont affiches avec leur raison et ne sont pas selectionnables
/** Fenêtre de choix du bâtiment d'arrivée d'un transfert. */
public class TransferDialog extends Dialog<Building> {

    private record Target(Building building, String refusal) {
    }

    /**
     * Construit la fenêtre.
     *
     * @param santa le Père Noël, qui dit quels bâtiments sont refusés
     * @param character le personnage à transférer
     * @param buildings les bâtiments du village
     */
    public TransferDialog(SantaClaus santa, Character character, List<Building> buildings) {
        setTitle("Transférer un personnage");
        setHeaderText("Où envoyer " + character.getName() + " ? (1 action)");

        ListView<Target> targets = new ListView<>();
        for (Building building : buildings) {
            if (building != character.getCurrentBuilding()) {
                targets.getItems().add(new Target(building,
                        santa.getTransferRefusal(character, character.getCurrentBuilding(), building)));
            }
        }
        targets.setCellFactory(list -> new ListCell<>() {
            /** Affiche le bâtiment, grisé avec la raison s'il est refusé. */
            @Override
            protected void updateItem(Target item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setDisable(false);
                    return;
                }
                boolean accepted = item.refusal() == null;
                setText((accepted ? "✔ " : "✖ ") + item.building().getName()
                        + (accepted ? "" : "  —  " + item.refusal()));
                setDisable(!accepted);
                setStyle(accepted ? "" : "-fx-opacity: 0.55;");
            }
        });
        targets.setPrefSize(520, 360);

        ButtonType transfer = new ButtonType("Transférer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(transfer, ButtonType.CANCEL);
        getDialogPane().setContent(new VBox(targets));
        getDialogPane().lookupButton(transfer).disableProperty().bind(
                targets.getSelectionModel().selectedItemProperty().isNull());
        targets.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null && selected.refusal() != null) {
                targets.getSelectionModel().clearSelection();
            }
        });

        // annuler ne coute rien : on ne renvoie un batiment que si OK a ete clique
        setResultConverter(button -> {
            Target selected = targets.getSelectionModel().getSelectedItem();
            return button == transfer && selected != null ? selected.building() : null;
        });
    }
}
