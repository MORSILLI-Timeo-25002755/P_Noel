package fr.timeoms.village;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.characters.Character;
import fr.timeoms.colony.LycanthropeColony;
import fr.timeoms.events.EventType;
import fr.timeoms.events.SimulationEventBus;
import fr.timeoms.santa.SantaClaus;

/**
 * Village du Père Noël : superficie et capacité d'accueil maximales, bâtiments et vues pour l'IHM.
 */
public class SantaVillage {
    private final SantaClaus santaClaus;
    private final int maxArea;
    private final int maxCapacity;
    private final List<Building> buildings = new ArrayList<>();
    private final SimulationEventBus eventBus;

    private final LycanthropeColony lycanthropeColony;

    public SantaVillage(int maxArea, int maxCapacity, SimulationEventBus eventBus) {
        if (maxArea <= 0 || maxCapacity <= 0) {
            throw new IllegalArgumentException("La superficie et la capacité du village doivent être positives");
        }
        this.santaClaus = SantaClaus.getInstance();
        this.maxArea = maxArea;
        this.maxCapacity = maxCapacity;
        this.eventBus = eventBus;
        this.lycanthropeColony = new LycanthropeColony(this, eventBus);
        santaClaus.setEventBus(eventBus);
    }

    // version qui ne leve rien, pour l'IHM et l'initialisation : le refus part dans le journal
    public boolean addBuilding(Building building) {
        try {
            placeBuilding(building);
            return true;
        } catch (VillageRuleException e) {
            logEvent(EventType.WARNING, "Construction refusée : " + e.getMessage());
            return false;
        }
    }

    public void placeBuilding(Building building) throws VillageRuleException {
        String reason = getBuildingRejectionReason(building);
        if (reason != null) {
            throw new VillageRuleException(reason);
        }
        buildings.add(building);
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

    // place un personnage dans un batiment du village en respectant la capacite d'accueil globale
    public boolean welcomeCharacter(Character character, Building target) {
        try {
            placeCharacter(character, target);
            return true;
        } catch (VillageRuleException e) {
            logEvent(EventType.WARNING, "Accueil refusé : " + e.getMessage());
            return false;
        }
    }

    public void placeCharacter(Character character, Building target) throws VillageRuleException {
        String reason = getWelcomeRejectionReason(character, target);
        if (reason != null) {
            throw new VillageRuleException(reason);
        }
        if (!character.moveTo(target)) {
            throw new VillageRuleException(character.getName() + " n'a pas pu entrer dans " + target.getName());
        }
    }

    public String getWelcomeRejectionReason(Character character, Building target) {
        if (character == null || target == null) return "Personnage ou bâtiment invalide";
        if (!buildings.contains(target)) return target.getName() + " ne fait pas partie du village";
        if (character.getCurrentBuilding() == null && !hasRoomForNewCharacter()) {
            return "Capacité d'accueil maximale du village atteinte (" + maxCapacity + ")";
        }
        return target.getRejectionReason(character);
    }

    public boolean hasRoomForNewCharacter() {
        return getTotalCharacterCount() < maxCapacity;
    }

    public int getTotalCharacterCount() {
        int count = 0;
        for (Building b : buildings) {
            count += b.numberOfCharacters();
        }
        return count;
    }

    public List<Character> getAllCharacters() {
        List<Character> all = new ArrayList<>();
        for (Building b : buildings) {
            all.addAll(b.getCharacters());
        }
        return all;
    }

    // vue batiment -> personnages pour l'IHM, dans l'ordre de construction
    public Map<Building, List<Character>> getCharactersByBuilding() {
        Map<Building, List<Character>> view = new LinkedHashMap<>();
        for (Building b : buildings) {
            view.put(b, List.copyOf(b.getCharacters()));
        }
        return view;
    }

    public <T extends Building> List<T> getBuildingsOfType(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Building b : buildings) {
            if (type.isInstance(b)) {
                result.add(type.cast(b));
            }
        }
        return result;
    }

    public List<Storage> getStorages() {
        return getBuildingsOfType(Storage.class);
    }

    public Optional<ClockTower> getClockTower() {
        return getBuildingsOfType(ClockTower.class).stream().findFirst();
    }

    public int getTotalChristmasMagic() {
        return ClockTower.getInstance().calculateTotalMagic(this);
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

    public LycanthropeColony getLycanthropeColony() {
        return lycanthropeColony;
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
