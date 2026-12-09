package fr.timeoms.characters;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.characters.capabilities.Workable;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.foods.Food;

// scellee : un personnage est soit un humanoide, soit une creature, rien d'autre
/**
 * Personnage de la simulation : il a un nom, un genre, un âge, de la faim, de la fatigue, de la magie de Noël et un état (repos ou activité).
 */
public abstract sealed class Character permits Humanoid, Creature {
    /** Faim minimale (personnage rassasié). */
    public static final int MIN_HUNGRINESS = 0;
    /** Faim maximale. */
    public static final int MAX_HUNGRINESS = 100;
    /** Faim d'un personnage à sa création. */
    public static final int DEFAULT_HUNGRINESS = 0;

    /** Fatigue minimale (personnage reposé). */
    public static final int MIN_TIREDNESS = 0;
    /** Fatigue maximale : le personnage est épuisé. */
    public static final int MAX_TIREDNESS = 100;
    /** Fatigue d'un personnage à sa création. */
    public static final int DEFAULT_TIREDNESS = 0;
    /** Fatigue récupérée à chaque tour de repos. */
    public static final int DEFAULT_REST_RECOVERY = 20;
    /** Fatigue gagnée par défaut lors d'une activité. */
    public static final int DEFAULT_ACTIVITY_FATIGUE = 10;

    /** Magie de Noël minimale d'un personnage. */
    public static final int MIN_CHRISTMAS_MAGIC = 0;
    /** Magie de Noël maximale d'un personnage. */
    public static final int MAX_CHRISTMAS_MAGIC = 1000;

    private final String name;
    private final Gender gender;
    private int age;
    private int hungriness;
    private int tiredness;
    private int christmasMagic;
    private CharacterState state;
    private boolean noisy;
    private Building current;
    private final SimulationEventBus eventBus;

    /**
     * Crée un personnage actif, sans faim ni fatigue, et le place dans le bâtiment donné s'il l'accepte.
     *
     * @param name nom du personnage, non vide
     * @param gender genre du personnage
     * @param age âge en années, positif ou nul
     * @param christmasMagic magie de Noël de départ
     * @param current bâtiment de départ, ou {@code null}
     * @param eventBus bus d'événements du journal, ou {@code null}
     * @throws IllegalArgumentException si le nom est vide, le genre nul, l'âge négatif ou la magie hors limites
     */
    protected Character(String name, Gender gender, int age, int christmasMagic,
                        Building current, SimulationEventBus eventBus) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du personnage ne peut pas être vide");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Le genre du personnage ne peut pas être nul");
        }
        if (age < 0) {
            throw new IllegalArgumentException("L'âge du personnage doit être positif ou nul");
        }
        if (christmasMagic < MIN_CHRISTMAS_MAGIC || christmasMagic > MAX_CHRISTMAS_MAGIC) {
            throw new IllegalArgumentException(
                    "La magie de Noël initiale doit être comprise entre "
                            + MIN_CHRISTMAS_MAGIC + " et " + MAX_CHRISTMAS_MAGIC
            );
        }

        this.name = name.trim();
        this.gender = gender;
        this.age = age;
        this.hungriness = DEFAULT_HUNGRINESS;
        this.tiredness = DEFAULT_TIREDNESS;
        this.christmasMagic = christmasMagic;
        this.state = CharacterState.ACTIVITY;
        this.noisy = false;
        this.eventBus = eventBus;
        if (current != null && current.addCharacter(this)) {
            this.current = current;
        }
        ClockTower.addTotal(getEffectiveChristmasMagic());
    }

    /** @return le nom du personnage */
    public String getName() {
        return name;
    }

    /** @return le genre du personnage */
    public Gender getGender() {
        return gender;
    }

    /** @return l'âge du personnage en années */
    public int getAge() {
        return age;
    }

    /** Fait vieillir le personnage d'un an. */
    public void ageUp() {
        age++;
    }

    /** @return la faim, entre {@link #MIN_HUNGRINESS} et {@link #MAX_HUNGRINESS} */
    public int getHungriness() {
        return hungriness;
    }

    /** @return la fatigue, entre {@link #MIN_TIREDNESS} et {@link #MAX_TIREDNESS} */
    public int getTiredness() {
        return tiredness;
    }

    /** @return la magie de Noël du personnage, avant multiplicateur */
    public int getChristmasMagic() {
        return christmasMagic;
    }

    /** @return le multiplicateur appliqué à la magie de Noël (1 par défaut) */
    public int getMagicMultiplier() {
        return 1;
    }

    /** @return la magie de Noël multipliée par le multiplicateur de magie */
    public int getEffectiveChristmasMagic() {
        return christmasMagic * getMagicMultiplier();
    }

    /** @return l'état du personnage (repos ou activité) */
    public CharacterState getState() {
        return state;
    }

    /** @return {@code true} si le personnage est au repos */
    public boolean isResting() {
        return state == CharacterState.REST;
    }

    /** @return {@code true} si le personnage est en activité */
    public boolean isActive() {
        return state == CharacterState.ACTIVITY;
    }

    /** @return {@code true} si la fatigue est au maximum */
    public boolean isExhausted() {
        return tiredness >= MAX_TIREDNESS;
    }

    /** @return {@code true} si le personnage a fait du bruit depuis la dernière remise à zéro */
    public boolean isNoisy() {
        return noisy;
    }

    /** Remet à zéro l'indicateur de bruit. */
    public void resetNoisy() {
        this.noisy = false;
    }

    /** Note que le personnage fait du bruit. */
    protected void markNoisy() {
        this.noisy = true;
    }

    /** Sort le personnage de son bâtiment actuel et arrête son travail s'il en avait un. */
    protected void leaveCurrentBuilding() {
        if (current != null) {
            current.removeCharacter(this);
            current = null;
        }
        if (this instanceof Workable workable) {
            workable.setWorking(false);
        }
    }

    /** Retire le personnage de la simulation : il quitte son bâtiment et perd toute sa magie de Noël. */
    public void removeFromSimulation() {
        leaveCurrentBuilding();
        decreaseMagic(getChristmasMagic());
    }

    /** @return le bâtiment où se trouve le personnage, ou {@code null} s'il n'est dans aucun */
    public Building getCurrentBuilding() {
        return current;
    }

    /** @return le bus d'événements du journal, ou {@code null} */
    public SimulationEventBus getSimulationEventBus() {
        return eventBus;
    }

    /** @return le cri propre à l'espèce du personnage */
    public abstract String getSound();

    /**
     * Fait émettre son cri au personnage, le marque comme bruyant et l'écrit dans le journal.
     *
     * @return le son émis
     */
    public String emitSound() {
        String sound = getSound();
        this.noisy = true;
        logEvent(EventType.INFO, name + " émet un son : « " + sound + " »");
        return sound;
    }

    /**
     * Raccourci vers {@link #emitSound()}.
     *
     * @return le son émis
     */
    public String makeSound() {
        return emitSound();
    }

    /**
     * Déplace le personnage vers un autre bâtiment, si celui-ci l'accepte.
     *
     * @param target bâtiment de destination
     * @return {@code true} si le déplacement a eu lieu, {@code false} si la cible est nulle, identique au bâtiment actuel ou refuse le personnage
     */
    public boolean moveTo(Building target) {
        if (target == null || target.equals(current)) {
            return false;
        }
        if (!target.canAccept(this)) {
            logEvent(EventType.WARNING, name + " ne peut pas entrer dans " + target.getName()
                    + " : " + target.getRejectionReason(this));
            return false;
        }
        if (current != null) {
            current.removeCharacter(this);
        }
        if (this instanceof Workable workable) {
            workable.setWorking(false);
        }
        target.addCharacter(this);
        this.current = target;
        logEvent(EventType.INFO, name + " s'est déplacé vers " + target.getName());
        return true;
    }

    /**
     * Synonyme de {@link #moveTo(Building)}.
     *
     * @param building bâtiment de destination
     * @return {@code true} si le déplacement a eu lieu
     */
    public boolean move(Building building) {
        return moveTo(building);
    }

    /** Met le personnage au repos s'il ne l'est pas déjà et lui fait récupérer de la fatigue. */
    public void rest() {
        if (!isResting()) {
            setState(CharacterState.REST);
        }
        decreaseTiredness(DEFAULT_REST_RECOVERY);
    }

    /** Remet le personnage en activité. */
    public void activate() {
        setState(CharacterState.ACTIVITY);
    }

    /**
     * Change l'état du personnage et le note dans le journal. Ne fait rien si l'état est nul, et avertit si l'état est inchangé. Un personnage qui s'endort arrête de travailler.
     *
     * @param state le nouvel état
     */
    public void setState(CharacterState state) {
        if (state == null) {
            return;
        }
        if (this.state == state) {
            if (state == CharacterState.REST) {
                logEvent(EventType.WARNING, name + " dormait déjà.");
            } else {
                logEvent(EventType.WARNING, name + " était déjà en activité.");
            }
            return;
        }
        this.state = state;
        if (state == CharacterState.ACTIVITY) {
            logEvent(EventType.INFO, name + " est maintenant en activité.");
        } else {
            if (this instanceof Workable workable) {
                workable.setWorking(false);
            }
            logEvent(EventType.INFO, name + " est en train de dormir.");
        }
    }

    /**
     * Augmente la faim, sans dépasser le maximum. Une valeur négative ou nulle est ignorée.
     *
     * @param amount points de faim à ajouter
     */
    public void increaseHungriness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.hungriness = Math.min(MAX_HUNGRINESS, this.hungriness + amount);
    }

    /**
     * Diminue la faim, sans descendre sous le minimum. Une valeur négative ou nulle est ignorée.
     *
     * @param amount points de faim à retirer
     */
    public void decreaseHungriness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.hungriness = Math.max(MIN_HUNGRINESS, this.hungriness - amount);
    }

    /**
     * Augmente la fatigue, sans dépasser le maximum. À fatigue maximale, le personnage passe en repos. Une valeur négative ou nulle est ignorée.
     *
     * @param amount points de fatigue à ajouter
     */
    public void increaseTiredness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.tiredness = Math.min(MAX_TIREDNESS, this.tiredness + amount);
        if (this.tiredness == MAX_TIREDNESS && !isResting()) {
            setState(CharacterState.REST);
            logEvent(EventType.WARNING, name + " est épuisé et passe en repos.");
        }
    }

    /**
     * Diminue la fatigue, sans descendre sous le minimum. Une valeur négative ou nulle est ignorée.
     *
     * @param amount points de fatigue à retirer
     */
    public void decreaseTiredness(int amount) {
        if (amount <= 0) {
            return;
        }
        this.tiredness = Math.max(MIN_TIREDNESS, this.tiredness - amount);
    }

    /**
     * Fait manger un aliment au personnage, ce qui réduit sa faim.
     *
     * @param food l'aliment à manger
     * @return {@code true} s'il a mangé, {@code false} si l'aliment est nul ou si le personnage dort
     */
    public boolean eat(Food food) {
        if (food == null) {
            return false;
        }
        if (isResting()) {
            logEvent(EventType.WARNING, name + " dort et ne peut pas manger.");
            return false;
        }
        decreaseHungriness(food.getNutritionalValue());
        logEvent(EventType.INFO, name + " mange : " + food.getDisplayName() + ".");
        return true;
    }

    /**
     * Augmente la magie de Noël. Une valeur négative ou nulle est ignorée.
     *
     * @param amount points de magie à ajouter
     */
    public void increaseMagic(int amount) {
        if (amount <= 0) {
            return;
        }
        addChristmasMagic(amount);
    }

    /**
     * Diminue la magie de Noël. Une valeur négative ou nulle est ignorée.
     *
     * @param amount points de magie à retirer
     */
    public void decreaseMagic(int amount) {
        if (amount <= 0) {
            return;
        }
        addChristmasMagic(-amount);
    }

    /**
     * Ajoute (ou retire, si négatif) de la magie de Noël dans les limites autorisées et met à jour le total de la tour de l'horloge.
     *
     * @param value variation de magie, positive ou négative
     */
    public void addChristmasMagic(int value) {
        int clamped = Math.clamp(christmasMagic + value, MIN_CHRISTMAS_MAGIC, MAX_CHRISTMAS_MAGIC);
        int delta = clamped - christmasMagic;
        if (delta == 0) {
            return;
        }
        christmasMagic = clamped;
        ClockTower.addTotal(delta * getMagicMultiplier());
    }

    /**
     * Écrit un événement dans le journal de la simulation, s'il y a un bus d'événements.
     *
     * @param type type de l'événement
     * @param message texte à afficher
     */
    protected void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }

    /** @return un texte avec les principales caractéristiques du personnage */
    @Override
    public String toString() {
        return "Character{" +
                "name='" + name + '\'' +
                ", gender=" + gender +
                ", age=" + age +
                ", hungriness=" + hungriness +
                ", tiredness=" + tiredness +
                ", christmasMagic=" + christmasMagic +
                ", state=" + state +
                '}';
    }
}
