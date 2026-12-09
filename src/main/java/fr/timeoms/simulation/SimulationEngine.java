package fr.timeoms.simulation;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.IMaintenable;
import fr.timeoms.buildings.Storage;
import fr.timeoms.characters.Character;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.Prank;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;
import fr.timeoms.util.TurnHistory;
import fr.timeoms.village.SantaVillage;

/**
 * Moteur temporel par tours, compatible avec le thread JavaFX : aucun appel bloquant,
 * c'est l'IHM qui déclenche chaque tour avec {@link #nextTurn()}.
 */
public class SimulationEngine {
    public static final int HOURS_PER_TURN = 4;
    public static final int HUNGER_PER_TURN = 5;
    public static final int STARVING_MAGIC_LOSS = 10;

    public static final double PRANKSTER_PROBABILITY = 0.10;
    public static final double PRANK_PROBABILITY = 0.50;
    public static final double DIRTINESS_PROBABILITY = 0.20;
    public static final double RESTOCK_PROBABILITY = 0.30;
    public static final int MAX_RESTOCK_QUANTITY = 5;
    public static final double SOUND_PROBABILITY = 0.15;
    public static final int HISTORY_SIZE = 20;

    private final SantaVillage village;
    private final SimulationEventBus eventBus;
    private final Random random;
    private final GrimEncounterResolver grimEncounterResolver;
    private final List<ITurnListener> listeners = new CopyOnWriteArrayList<>();
    private final GameRules rules;
    private final TurnHistory<Integer> magicHistory = new TurnHistory<>(HISTORY_SIZE);
    private SimulationPhase phase;
    private GameState gameState;
    private int turn;
    private int grimEncounters;

    public SimulationEngine(SantaVillage village, GameRules rules, Random random) {
        this.village = Objects.requireNonNull(village, "Le moteur a besoin d'un village");
        this.random = Objects.requireNonNull(random, "Le générateur aléatoire ne peut pas être nul");
        this.eventBus = village.getEventBus();
        this.grimEncounterResolver = new GrimEncounterResolver(eventBus, random);
        this.rules = Objects.requireNonNull(rules, "Les règles de la partie ne peuvent pas être nulles");
        this.phase = SimulationPhase.PLAYER_TURN;
        this.gameState = GameState.RUNNING;
        this.turn = 0;
        village.getSantaClaus().setMaxActionsPerTurn(rules.maxActionsPerTurn());
        village.getSantaClaus().startNewTurn();
        magicHistory.record(village.getTotalChristmasMagic());
    }

    public SimulationEngine(SantaVillage village, GameRules rules) {
        this(village, rules, new Random());
    }

    public SimulationEngine(SantaVillage village, Random random) {
        this(village, GameRules.sandbox(), random);
    }

    public SimulationEngine(SantaVillage village) {
        this(village, GameRules.sandbox(), new Random());
    }

    /**
     * Joue un intervalle de temps complet puis rend la main au Père Noël.
     * Passe synchrone et rapide : pas de while(true) ni de Thread.sleep, c'est le bouton
     * "Tour suivant" ou la Timeline JavaFX qui décide quand l'appeler.
     */
    public void nextTurn() {
        if (phase != SimulationPhase.PLAYER_TURN) {
            return;
        }
        phase = SimulationPhase.SIMULATION;
        turn++;

        advanceClock();
        updateCharacters();
        runBuildingActivities();
        degradeBuildings();
        restockStorages();
        emitRandomSounds();
        resolveGrimEncounters();
        village.getLycanthropeColony().advanceColonyTurn(getClock().isMatingSeason(), random);
        magicHistory.record(village.getTotalChristmasMagic());

        if (checkGameState().isOver()) {
            endGame();
            return;
        }
        startPlayerTurn();
    }

    // aussi appelable par le controleur apres une action du joueur
    public GameState checkGameState() {
        if (gameState.isOver()) {
            return gameState;
        }
        int totalMagic = village.getTotalChristmasMagic();
        if (totalMagic >= rules.victoryMagicThreshold()) {
            gameState = GameState.VICTORY_SANTA_TOUR;
        } else if (totalMagic <= rules.defeatMagicThreshold()) {
            gameState = GameState.DEFEAT_LOW_MAGIC;
        }
        return gameState;
    }

    // une action du Pere Noel peut suffire a lancer la tournee (ou a tout perdre)
    public void afterPlayerAction() {
        if (phase == SimulationPhase.PLAYER_TURN && checkGameState().isOver()) {
            endGame();
        }
    }

    private void endGame() {
        phase = SimulationPhase.GAME_OVER;
        EventType type = gameState == GameState.VICTORY_SANTA_TOUR ? EventType.VICTORY : EventType.DEFEAT;
        logEvent(type, gameState.getDisplayName() + " (tour " + turn + ", magie totale "
                + village.getTotalChristmasMagic() + ")");
        notifyListeners();
    }

    public VillageStatus getStatus() {
        ClockTower clock = getClock();
        return new VillageStatus(turn, clock.getFormattedTime(), clock.isMatingSeason(),
                village.getTotalChristmasMagic(), rules.defeatMagicThreshold(), rules.victoryMagicThreshold(),
                village.getTotalCharacterCount(), village.getMaxCapacity(),
                village.getUsedArea(), village.getMaxArea(),
                village.getSantaClaus().getRemainingActions(), village.getSantaClaus().getMaxActionsPerTurn());
    }

    public GameSummary getSummary() {
        return new GameSummary(gameState, turn, getClock().getFormattedTime(),
                village.getTotalChristmasMagic(), village.getTotalCharacterCount(), grimEncounters);
    }

    private void advanceClock() {
        ClockTower clock = getClock();
        boolean wasMatingSeason = clock.isMatingSeason();
        clock.advanceTime(HOURS_PER_TURN);
        logEvent(EventType.NEW_TURN, "Tour " + turn + " - " + clock.getFormattedTime());
        if (!wasMatingSeason && clock.isMatingSeason()) {
            logEvent(EventType.INFO, "La saison des amours commence chez les lycanthropes.");
        }
    }

    // faim, lutins farceurs et fonte des bonshommes de neige
    private void updateCharacters() {
        for (Character c : village.getAllCharacters()) {
            c.resetNoisy();
            boolean wasStarving = c.getHungriness() >= Character.MAX_HUNGRINESS;
            c.increaseHungriness(HUNGER_PER_TURN);
            if (c.getHungriness() >= Character.MAX_HUNGRINESS) {
                c.decreaseMagic(STARVING_MAGIC_LOSS);
                // on previent une seule fois, sinon le journal est noye tant qu'il reste affame
                if (!wasStarving) {
                    logEvent(EventType.WARNING, c.getName() + " est affamé et perd de la magie de Noël à chaque tour.");
                }
            }
            if (c instanceof Elf elf) {
                updateElf(elf);
            } else if (c instanceof LivingSnowman snowman) {
                snowman.onTurnElapsed();
            }
        }
    }

    private void updateElf(Elf elf) {
        elf.onTurnElapsed();
        if (!elf.isPrankster()) {
            if (random.nextDouble() < PRANKSTER_PROBABILITY) {
                elf.transformIntoPrankster();
            }
        } else if (random.nextDouble() < PRANK_PROBABILITY) {
            Prank[] pranks = Prank.values();
            elf.makePrank(pranks[random.nextInt(pranks.length)]);
        }
    }

    private void runBuildingActivities() {
        for (Building b : village.getBuildings()) {
            b.performAutomaticActivities(village);
        }
    }

    // ce sont les occupants qui salissent : un batiment vide garde sa proprete
    private void degradeBuildings() {
        for (Building b : village.getBuildings()) {
            if (b instanceof IMaintenable maintenable && b.numberOfCharacters() > 0
                    && random.nextDouble() < DIRTINESS_PROBABILITY * maintenable.getDirtinessMultiplier()) {
                DegreeCleanliness before = b.getIndicator();
                maintenable.degrade();
                if (before != b.getIndicator()) {
                    logEvent(EventType.WARNING, b.getName() + " se salit (" + b.getIndicator() + ").");
                }
            }
        }
    }

    private void restockStorages() {
        Food[] foods = Food.values();
        for (Storage storage : village.getStorages()) {
            if (random.nextDouble() < RESTOCK_PROBABILITY) {
                Food food = foods[random.nextInt(foods.length)];
                int added = storage.addFood(food, 1 + random.nextInt(MAX_RESTOCK_QUANTITY));
                if (added > 0) {
                    logEvent(EventType.INFO, storage.getName() + " reçoit " + added + " x " + food.getDisplayName() + ".");
                }
            }
        }
    }

    private void emitRandomSounds() {
        for (Character c : village.getAllCharacters()) {
            if (!c.isResting() && random.nextDouble() < SOUND_PROBABILITY) {
                c.emitSound();
            }
        }
    }

    private void resolveGrimEncounters() {
        for (Building b : village.getBuildings()) {
            if (grimEncounterResolver.resolve(b).isPresent()) {
                grimEncounters++;
            }
        }
    }

    // passe la main au Pere Noel : budget d'actions remis a zero et vues prevenues
    private void startPlayerTurn() {
        phase = SimulationPhase.PLAYER_TURN;
        village.getSantaClaus().startNewTurn();
        notifyListeners();
    }

    private void notifyListeners() {
        for (ITurnListener listener : listeners) {
            listener.onTurnEnded(this);
        }
    }

    public void addTurnListener(ITurnListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeTurnListener(ITurnListener listener) {
        listeners.remove(listener);
    }

    // magie totale des derniers tours, pour afficher la tendance dans l'IHM
    public TurnHistory<Integer> getMagicHistory() {
        return magicHistory;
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

    public GameState getGameState() {
        return gameState;
    }

    public boolean isGameOver() {
        return gameState.isOver();
    }

    public GameRules getRules() {
        return rules;
    }

    public ClockTower getClock() {
        return ClockTower.getInstance();
    }

    private void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }
}
