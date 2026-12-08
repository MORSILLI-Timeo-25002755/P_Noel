package fr.timeoms.simulation;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.timeoms.buildings.ClockTower;
import fr.timeoms.santa.SantaClaus;
import fr.timeoms.village.SantaVillage;

public class SimulationEngine {
    public static final int HOURS_PER_TURN = 4;

    private final SantaVillage village;
    private final Random random;
    private final GrimEncounterResolver grimEncounterResolver;
    private final List<ITurnListener> listeners = new CopyOnWriteArrayList<>();
    private SimulationPhase phase;
    private int turn;

    public SimulationEngine(SantaVillage village, Random random) {
        this.village = Objects.requireNonNull(village, "Le moteur a besoin d'un village");
        this.random = Objects.requireNonNull(random, "Le générateur aléatoire ne peut pas être nul");
        this.grimEncounterResolver = new GrimEncounterResolver(village.getEventBus(), random);
        this.phase = SimulationPhase.PLAYER_TURN;
        this.turn = 0;
    }

    public SimulationEngine(SantaVillage village) {
        this(village, new Random());
    }

    public void addTurnListener(ITurnListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeTurnListener(ITurnListener listener) {
        listeners.remove(listener);
    }

    public SantaVillage getVillage() {
        return village;
    }

    public SimulationPhase getPhase() {
        return phase;
    }

    public boolean isPlayerTurn() {
        return phase == SimulationPhase.PLAYER_TURN;
    }

    public int getTurn() {
        return turn;
    }

    protected Random getRandom() {
        return random;
    }

    protected GrimEncounterResolver getGrimEncounterResolver() {
        return grimEncounterResolver;
    }

    // passe la main au Pere Noel : budget d'actions remis a zero et vues prevenues
    protected void startPlayerTurn() {
        phase = SimulationPhase.PLAYER_TURN;
        SantaClaus santa = village.getSantaClaus();
        santa.startNewTurn();
        for (ITurnListener listener : listeners) {
            listener.onTurnEnded(this);
        }
    }

    protected ClockTower getClock() {
        return ClockTower.getInstance();
    }
}
