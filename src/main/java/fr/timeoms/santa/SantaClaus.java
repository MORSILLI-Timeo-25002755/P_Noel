package fr.timeoms.santa;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.IMaintenable;
import fr.timeoms.buildings.MaintenanceResult;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

/**
 * Le Père Noël unique (Singleton). Il n'a aucune caractéristique : ce n'est pas un Character,
 * juste celui que le joueur dirige, avec un nombre d'actions limité par tour.
 */
public final class SantaClaus {
    public static final int DEFAULT_MAX_ACTIONS_PER_TURN = 4;
    public static final String NO_ACTION_LEFT_MESSAGE = "Plus aucune action disponible pour ce tour";

    // singleton : un seul Pere Noel dans la simulation
    private static SantaClaus instance;

    private int maxActionsPerTurn;
    private int remainingActions;
    private SimulationEventBus eventBus;

    private SantaClaus() {
        this.maxActionsPerTurn = DEFAULT_MAX_ACTIONS_PER_TURN;
        this.remainingActions = DEFAULT_MAX_ACTIONS_PER_TURN;
    }

    public static SantaClaus getInstance() {
        if (instance == null) {
            instance = new SantaClaus();
        }
        return instance;
    }

    // utile pour reset entre deux parties ou tests
    public static void resetInstance() {
        instance = null;
    }

    public void setEventBus(SimulationEventBus eventBus) {
        this.eventBus = eventBus;
    }

    public int getMaxActionsPerTurn() {
        return maxActionsPerTurn;
    }

    public void setMaxActionsPerTurn(int maxActionsPerTurn) {
        if (maxActionsPerTurn <= 0) {
            throw new IllegalArgumentException("Le Père Noël doit avoir au moins une action par tour");
        }
        this.maxActionsPerTurn = maxActionsPerTurn;
        this.remainingActions = Math.min(remainingActions, maxActionsPerTurn);
    }

    public int getRemainingActions() {
        return remainingActions;
    }

    public boolean hasActionsLeft() {
        return remainingActions > 0;
    }

    // appele par le moteur au debut de chaque tour du joueur
    public void startNewTurn() {
        remainingActions = maxActionsPerTurn;
    }

    // consulter un batiment est gratuit, ca ne consomme pas d'action
    public BuildingReport examineBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Aucun bâtiment à examiner");
        }
        return BuildingReport.of(building);
    }

    // null si l'entretien est possible, sinon la raison affichee en infobulle dans l'IHM
    public String getMaintenanceRefusal(Building building) {
        if (building == null) {
            return "Aucun bâtiment sélectionné";
        }
        if (!hasActionsLeft()) {
            return NO_ACTION_LEFT_MESSAGE;
        }
        if (!(building instanceof IMaintenable)) {
            return building.getName() + " ne nécessite pas d'entretien";
        }
        if (building.getIndicator() == DegreeCleanliness.GOOD) {
            return building.getName() + " est déjà propre";
        }
        if (building.numberOfCharacters() > 0) {
            return building.getName() + " doit être vide pour être entretenu";
        }
        return null;
    }

    public ActionResult requestMaintenance(Building building) {
        String refusal = getMaintenanceRefusal(building);
        if (refusal != null) {
            return ActionResult.failure(refusal);
        }
        if (((IMaintenable) building).maintain() != MaintenanceResult.DONE) {
            return ActionResult.failure("L'entretien de " + building.getName() + " a échoué");
        }
        consumeAction();
        logEvent(EventType.INFO, "Le Père Noël a fait entretenir " + building.getName() + ".");
        return ActionResult.success(building.getName() + " est de nouveau propre");
    }

    // meme principe pour le transfert : l'IHM grise les batiments refuses avec cette raison
    public String getTransferRefusal(Character character, Building source, Building target) {
        if (character == null || source == null || target == null) {
            return "Transfert incomplet : personnage ou bâtiment manquant";
        }
        if (!hasActionsLeft()) {
            return NO_ACTION_LEFT_MESSAGE;
        }
        if (source.equals(target)) {
            return character.getName() + " est déjà dans " + target.getName();
        }
        if (!source.getCharacters().contains(character)) {
            return character.getName() + " n'est pas dans " + source.getName();
        }
        // passerelle TD4 : seul un lycanthrope solitaire peut etre deplace seul, une meute reste groupee
        if (character instanceof Lycanthrope lycan && !lycan.isSolitary()) {
            return lycan.getName() + " fait partie d'une meute et ne peut pas être déplacé seul";
        }
        if (!target.canAccept(character)) {
            return target.getRejectionReason(character);
        }
        return null;
    }

    public ActionResult transferCharacter(Character character, Building source, Building target) {
        String refusal = getTransferRefusal(character, source, target);
        if (refusal != null) {
            return ActionResult.failure(refusal);
        }
        if (!character.moveTo(target)) {
            return ActionResult.failure("Le transfert de " + character.getName() + " a échoué");
        }

        consumeAction();
        logEvent(EventType.INFO, "Le Père Noël a transféré " + character.getName()
                + " de " + source.getName() + " vers " + target.getName() + ".");
        return ActionResult.success(character.getName() + " est maintenant dans " + target.getName());
    }

    // une action n'est consommee que si elle a reussi
    private void consumeAction() {
        if (remainingActions > 0) {
            remainingActions--;
        }
    }

    private void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }
}
