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
    /** Nombre d'actions par tour au départ. */
    public static final int DEFAULT_MAX_ACTIONS_PER_TURN = 4;
    /** Message de refus quand il ne reste plus d'action. */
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

    /** @return l'unique Père Noël, créé au premier appel */
    public static SantaClaus getInstance() {
        if (instance == null) {
            instance = new SantaClaus();
        }
        return instance;
    }

    // utile pour reset entre deux parties ou tests
    /** Oublie le Père Noël actuel pour repartir d'une nouvelle partie. */
    public static void resetInstance() {
        instance = null;
    }

    /** @param eventBus bus d'événements où il écrit dans le journal */
    public void setEventBus(SimulationEventBus eventBus) {
        this.eventBus = eventBus;
    }

    /** @return le nombre d'actions par tour */
    public int getMaxActionsPerTurn() {
        return maxActionsPerTurn;
    }

    /**
     * Change le nombre d'actions par tour ; les actions restantes ne dépassent jamais ce maximum.
     *
     * @param maxActionsPerTurn nouveau maximum
     * @throws IllegalArgumentException s'il n'est pas strictement positif
     */
    public void setMaxActionsPerTurn(int maxActionsPerTurn) {
        if (maxActionsPerTurn <= 0) {
            throw new IllegalArgumentException("Le Père Noël doit avoir au moins une action par tour");
        }
        this.maxActionsPerTurn = maxActionsPerTurn;
        this.remainingActions = Math.min(remainingActions, maxActionsPerTurn);
    }

    /** @return le nombre d'actions restantes ce tour */
    public int getRemainingActions() {
        return remainingActions;
    }

    /** @return vrai s'il reste au moins une action ce tour */
    public boolean hasActionsLeft() {
        return remainingActions > 0;
    }

    // appele par le moteur au debut de chaque tour du joueur
    /** Redonne au Père Noël toutes ses actions pour le nouveau tour. */
    public void startNewTurn() {
        remainingActions = maxActionsPerTurn;
    }

    // consulter un batiment est gratuit, ca ne consomme pas d'action
    /**
     * Examine un bâtiment (gratuit).
     *
     * @param building le bâtiment à examiner
     * @return sa fiche d'inspection
     * @throws IllegalArgumentException si le bâtiment est nul
     */
    public BuildingReport examineBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Aucun bâtiment à examiner");
        }
        return BuildingReport.of(building);
    }

    // null si l'entretien est possible, sinon la raison affichee en infobulle dans l'IHM
    /**
     * Dit pourquoi un bâtiment ne peut pas être entretenu maintenant.
     *
     * @param building le bâtiment visé
     * @return la raison du refus, ou {@code null} si l'entretien est possible
     */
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

    /**
     * Fait entretenir un bâtiment, ce qui coûte une action si ça réussit.
     *
     * @param building le bâtiment à nettoyer
     * @return le résultat à afficher au joueur
     */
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
    /**
     * Dit pourquoi un personnage ne peut pas être transféré vers un bâtiment.
     *
     * @param character le personnage à déplacer
     * @param source le bâtiment où il se trouve
     * @param target le bâtiment d'arrivée
     * @return la raison du refus, ou {@code null} si le transfert est possible
     */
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

    /**
     * Transfère un personnage d'un bâtiment à un autre, ce qui coûte une action si ça réussit.
     *
     * @param character le personnage à déplacer
     * @param source le bâtiment de départ
     * @param target le bâtiment d'arrivée
     * @return le résultat à afficher au joueur
     */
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
