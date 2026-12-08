package fr.timeoms.village;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.santa.SantaClaus;

public class SantaVillage {
    private final SantaClaus santaClaus;
    private final int maxArea;
    private final int maxCapacity;
    private final List<Building> buildings = new ArrayList<>();
    private final SimulationEventBus eventBus;

    // TODO a decommenter quand LycanthropeColony (#27) sera faite
    // private final LycanthropeColony lycanthropeColony;

    public SantaVillage(int maxArea, int maxCapacity, SimulationEventBus eventBus) {
        if (maxArea <= 0 || maxCapacity <= 0) {
            throw new IllegalArgumentException("La superficie et la capacité du village doivent être positives");
        }
        this.santaClaus = SantaClaus.getInstance();
        this.maxArea = maxArea;
        this.maxCapacity = maxCapacity;
        this.eventBus = eventBus;
        santaClaus.setEventBus(eventBus);
    }

    public boolean addBuilding(Building building) {
        String reason = getBuildingRejectionReason(building);
        if (reason != null) {
            logEvent(EventType.WARNING, "Construction refusée : " + reason);
            return false;
        }
        buildings.add(building);
        return true;
    }

    // null si le batiment peut etre construit, sinon la raison du refus (affichable dans l'IHM)
    public String getBuildingRejectionReason(Building building) {
        if (building == null) return "Bâtiment invalide";
        if (buildings.contains(building)) return building.getName() + " fait déjà partie du village";
        if (getUsedArea() + building.getArea() > maxArea) {
            return "Superficie maximale du village dépassée (" + getRemainingArea() + " m² restants)";
        }
        // maison du Pere Noel et tour de l'horloge : un seul exemplaire
        if ((building instanceof SantaHouse || building instanceof ClockTower) && containsType(building.getClass())) {
            return building.getName() + " existe déjà dans le village";
        }
        return null;
    }

    private boolean containsType(Class<? extends Building> type) {
        for (Building b : buildings) {
            if (type.isInstance(b)) return true;
        }
        return false;
    }

    public int getUsedArea() {
        int sum = 0;
        for (Building b : buildings) {
            sum += b.getArea();
        }
        return sum;
    }

    public int getRemainingArea() {
        return maxArea - getUsedArea();
    }

    public SantaClaus getSantaClaus() {
        return santaClaus;
    }

    public int getMaxArea() {
        return maxArea;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    public SimulationEventBus getEventBus() {
        return eventBus;
    }

    private void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }
}
