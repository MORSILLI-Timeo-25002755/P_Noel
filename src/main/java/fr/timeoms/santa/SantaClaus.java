package fr.timeoms.santa;

import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;

// le Pere Noel n'a aucune caracteristique : ce n'est pas un Character, juste celui que dirige le joueur
public final class SantaClaus {
    public static final int DEFAULT_MAX_ACTIONS_PER_TURN = 4;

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

    // une action n'est consommee que si elle a reussi
    protected void consumeAction() {
        if (remainingActions > 0) {
            remainingActions--;
        }
    }

    protected void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }
}
