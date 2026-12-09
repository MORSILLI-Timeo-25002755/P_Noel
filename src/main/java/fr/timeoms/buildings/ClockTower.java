package fr.timeoms.buildings;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

import fr.timeoms.characters.Character;
import fr.timeoms.village.SantaVillage;

/** Tour de l'horloge : bâtiment unique qui garde l'heure et le jour du village et calcule la magie totale. */
public class ClockTower extends Building implements IMaintenable {
    private static final int DEFAULT_AREA = 15;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    // saison des amours simplifiee : le dernier jour de chaque cycle (la reproduction arrive avec #21)
    /** Nombre de jours entre deux saisons des amours. */
    public static final int MATING_SEASON_CYCLE_DAYS = 3;

    // singleton batiment unique
    private static ClockTower instance;

    // garde temporairement tant que Character utilise encore ClockTower.addTotal
    private static int total = 0;

    private LocalTime currentTime;
    private int currentDay;

    private ClockTower() {
        super("Tour de l'horloge", DEFAULT_AREA, 0, DegreeCleanliness.GOOD, false);
        this.currentTime = LocalTime.of(8, 0);
        this.currentDay = 1;
    }

    /** @return l'unique tour de l'horloge, créée au premier appel */
    public static ClockTower getInstance() {
        if (instance == null) {
            instance = new ClockTower();
        }
        return instance;
    }

    /** Supprime l'instance et remet le total à zéro pour une nouvelle partie. */
    public static void resetInstance() {
        instance = null;
        total = 0;
    }

    /**
     * Ajoute (ou retire) une valeur au total, qui ne descend jamais sous 0.
     *
     * @param value valeur à ajouter
     */
    public static void addTotal(int value) {
        ClockTower.total = Math.max(0, ClockTower.total + value);
    }

    /** @return le total mémorisé */
    public static int getTotal() {
        return total;
    }

    // calcul dynamique de la magie totale sur les batiments
    /**
     * Additionne la magie de Noël effective des personnages de ces bâtiments.
     *
     * @param buildings bâtiments à parcourir
     * @return la magie totale, 0 si la collection est {@code null}
     */
    public int calculateTotalMagic(Collection<Building> buildings) {
        if (buildings == null) return 0;
        int sum = 0;
        for (Building b : buildings) {
            if (b == null) continue;
            for (Character c : b.getCharacters()) {
                sum += c.getEffectiveChristmasMagic();
            }
        }
        return sum;
    }

    /**
     * @param village village à analyser
     * @return la magie de Noël totale du village, 0 si {@code null}
     */
    public int calculateTotalMagic(SantaVillage village) {
        if (village == null) return 0;
        return calculateTotalMagic(village.getBuildings());
    }

    // avance l'heure du village a chaque tour
    /**
     * Avance l'heure du village et passe au jour suivant si besoin.
     *
     * @param hours nombre d'heures à ajouter, ignoré s'il est inférieur ou égal à 0
     */
    public void advanceTime(int hours) {
        if (hours <= 0) return;
        int totalHours = currentTime.getHour() + hours;
        currentDay += totalHours / 24;
        currentTime = LocalTime.of(totalHours % 24, currentTime.getMinute());
    }

    /** Avance l'heure d'une heure. */
    public void advanceOneHour() {
        advanceTime(1);
    }

    /** @return l'heure actuelle du village */
    public LocalTime getCurrentTime() {
        return currentTime;
    }

    /** @param currentTime nouvelle heure, ignorée si {@code null} */
    public void setCurrentTime(LocalTime currentTime) {
        if (currentTime != null) {
            this.currentTime = currentTime;
        }
    }

    /** @return le numéro du jour actuel */
    public int getCurrentDay() {
        return currentDay;
    }

    /** @param currentDay nouveau jour, ignoré s'il est inférieur à 1 */
    public void setCurrentDay(int currentDay) {
        if (currentDay >= 1) {
            this.currentDay = currentDay;
        }
    }

    /** @return {@code true} si on est en saison des amours */
    public boolean isMatingSeason() {
        return currentDay % MATING_SEASON_CYCLE_DAYS == 0;
    }

    /** @return le jour et l'heure sous la forme « Jour 3 - 14:00 » */
    public String getFormattedTime() {
        return "Jour " + currentDay + " - " + currentTime.format(TIME_FORMAT);
    }

    /** La tour de l'horloge reste toujours fermée. */
    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    /** La tour n'accueille aucun personnage. */
    @Override
    protected String getRestrictionReason(Character c) {
        return "La tour de l'horloge n'accueille aucun personnage";
    }
}
