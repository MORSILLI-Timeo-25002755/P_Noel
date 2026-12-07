package fr.timeoms.buildings;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

import fr.timeoms.characters.ICharacter;

public class ClockTower extends Building implements IMaintenable {
    private static final int DEFAULT_AREA = 15;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    // singleton batiment unique
    private static ClockTower instance;

    // garde temporairement tant que ICharacter utilise encore ClockTower.addTotal
    private static int total = 0;

    private LocalTime currentTime;
    private int currentDay;

    private ClockTower() {
        super("Tour de l'horloge", DEFAULT_AREA, 0, DegreeCleanliness.GOOD, false);
        this.currentTime = LocalTime.of(8, 0);
        this.currentDay = 1;
    }

    public static ClockTower getInstance() {
        if (instance == null) {
            instance = new ClockTower();
        }
        return instance;
    }

    public static void resetInstance() {
        instance = null;
        total = 0;
    }

    public static void addTotal(int value) {
        ClockTower.total = Math.max(0, ClockTower.total + value);
    }

    public static int getTotal() {
        return total;
    }

    // calcul dynamique de la magie totale sur les batiments
    public int calculateTotalMagic(Collection<Building> buildings) {
        if (buildings == null) return 0;
        int sum = 0;
        for (Building b : buildings) {
            if (b == null) continue;
            for (ICharacter c : b.getCharacters()) {
                // TODO remplacer par c.getEffectiveChristmasMagic() quand l'issue #6 (VisitorChild x2) sera faite
                // sum += c.getEffectiveChristmasMagic();
                sum += c.getChristmas_magic();
            }
        }
        return sum;
    }

    // TODO decommenter quand SantaVillage (#16) et getEffectiveChristmasMagic (#6) seront implementes
    // public int calculateTotalMagic(SantaVillage village) {
    //     if (village == null) return 0;
    //     return calculateTotalMagic(village.getBuildings());
    // }

    // avance l'heure du village a chaque tour
    public void advanceTime(int hours) {
        if (hours <= 0) return;
        int totalHours = currentTime.getHour() + hours;
        currentDay += totalHours / 24;
        currentTime = LocalTime.of(totalHours % 24, currentTime.getMinute());
    }

    public void advanceOneHour() {
        advanceTime(1);
    }

    public LocalTime getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(LocalTime currentTime) {
        if (currentTime != null) {
            this.currentTime = currentTime;
        }
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public void setCurrentDay(int currentDay) {
        if (currentDay >= 1) {
            this.currentDay = currentDay;
        }
    }

    public String getFormattedTime() {
        return "Jour " + currentDay + " - " + currentTime.format(TIME_FORMAT);
    }

    @Override
    public void setOpen(boolean open) {
        super.setOpen(false);
    }

    @Override
    protected String getRestrictionReason(ICharacter c) {
        return "La tour de l'horloge n'accueille aucun personnage";
    }
}
