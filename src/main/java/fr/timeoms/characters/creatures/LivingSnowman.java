package fr.timeoms.characters.creatures;

import fr.timeoms.buildings.Building;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Gender;
import fr.timeoms.characters.capabilities.FantasticBeing;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;

/** Bonhomme de neige vivant : il fond s'il reste trop longtemps à l'intérieur. */
public class LivingSnowman extends Creature implements FantasticBeing {
    /** Magie de Noël par défaut à la création. */
    public static final int DEFAULT_INITIAL_MAGIC = 90;
    /** Nombre de tours qu'il peut passer en intérieur ; au tour suivant il fond. */
    public static final int MAX_INDOOR_TURNS = 3;
    /** Cri du bonhomme de neige. */
    public static final String SPECIES_SOUND = "Brrr ! Quelle belle neige fraîche !";

    private int indoorTurns;
    private boolean melted;

    /**
     * Crée un bonhomme de neige qui n'a pas encore fondu ; les paramètres sont ceux de {@link Character}.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public LivingSnowman(String name, Gender gender, int age, int christmasMagic,
                         Building current, SimulationEventBus eventBus) {
        super(name, gender, age, christmasMagic, current, eventBus);
        this.indoorTurns = 0;
        this.melted = false;
    }

    /**
     * Crée un bonhomme de neige avec la magie de Noël par défaut.
     *
     * @param name nom du personnage
     * @param gender genre du personnage
     * @param age âge en années
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     */
    public LivingSnowman(String name, Gender gender, int age, Building current, SimulationEventBus eventBus) {
        this(name, gender, age, DEFAULT_INITIAL_MAGIC, current, eventBus);
    }

    /** @return le cri du bonhomme de neige */
    @Override
    public String getSound() {
        return SPECIES_SOUND;
    }

    /** @return le nombre de tours consécutifs passés en intérieur */
    public int getIndoorTurns() {
        return indoorTurns;
    }

    /** @return {@code true} s'il a fondu */
    public boolean isMelted() {
        return melted;
    }

    /** @return {@code true} s'il n'a pas fondu */
    public boolean isAlive() {
        return !melted;
    }

    // Règle spéciale : incrémente le compteur en intérieur, réinitialise en extérieur, fond au-delà de MAX_INDOOR_TURNS
    /**
     * Fait passer un tour : compte les tours en intérieur, remet le compteur à zéro en extérieur et fait fondre le bonhomme quand la limite est dépassée.
     *
     * @return {@code false} s'il a fondu (ou avait déjà fondu), {@code true} sinon
     */
    public boolean onTurnElapsed() {
        if (melted) {
            return false;
        }
        Building current = getCurrentBuilding();
        if (current == null || current.isOpen()) {
            indoorTurns = 0;
            return true;
        }
        indoorTurns++;
        if (indoorTurns > MAX_INDOOR_TURNS) {
            melt();
            return false;
        }
        return true;
    }

    private void melt() {
        melted = true;
        leaveCurrentBuilding();
        decreaseMagic(getChristmasMagic());
        logEvent(EventType.WARNING,
                getName() + " a fondu après être resté trop longtemps en intérieur !");
    }

    /**
     * Déplace le bonhomme de neige, sauf s'il a fondu. Arriver dans un bâtiment ouvert remet son compteur à zéro.
     *
     * @param target bâtiment de destination
     * @return {@code true} si le déplacement a eu lieu
     */
    @Override
    public boolean moveTo(Building target) {
        if (melted) {
            return false;
        }
        boolean moved = super.moveTo(target);
        if (moved && target.isOpen()) {
            indoorTurns = 0;
        }
        return moved;
    }

    /**
     * Un bonhomme fondu ne mange plus.
     *
     * @param food l'aliment à manger
     * @return {@code true} s'il a mangé
     */
    @Override
    public boolean eat(Food food) {
        if (melted) {
            return false;
        }
        return super.eat(food);
    }

    /** @return {@code false} s'il a fondu, sinon le résultat du comportement par défaut de {@link FantasticBeing} */
    @Override
    public boolean behaveAsFantasticBeing() {
        if (melted) {
            return false;
        }
        return FantasticBeing.super.behaveAsFantasticBeing();
    }
}
