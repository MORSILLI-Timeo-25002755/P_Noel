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

    /**
     * Crée un village vide.
     *
     * @param maxArea superficie maximale en m²
     * @param maxCapacity nombre maximum de personnages
     * @param eventBus bus d'événements du journal
     * @throws IllegalArgumentException si la superficie ou la capacité n'est pas positive
     */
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
    /**
     * Construit un bâtiment, le refus est écrit dans le journal.
     *
     * @param building bâtiment à construire
     * @return {@code true} si le bâtiment a été construit
     */
    public boolean addBuilding(Building building) {
        try {
            placeBuilding(building);
            return true;
        } catch (VillageRuleException e) {
            logEvent(EventType.WARNING, "Construction refusée : " + e.getMessage());
            return false;
        }
    }

    /**
     * Construit un bâtiment.
     *
     * @param building bâtiment à construire
     * @throws VillageRuleException si une règle du village l'interdit
     */
    public void placeBuilding(Building building) throws VillageRuleException {
        String reason = getBuildingRejectionReason(building);
        if (reason != null) {
            throw new VillageRuleException(reason);
        }
        buildings.add(building);
    }

    // null si le batiment peut etre construit, sinon la raison du refus (affichable dans l'IHM)
    /**
     * @param building bâtiment à construire
     * @return la raison du refus, ou {@code null} s'il peut être construit
     */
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
    /**
     * Place un personnage dans un bâtiment, le refus est écrit dans le journal.
     *
     * @param character personnage à accueillir
     * @param target bâtiment de destination
     * @return {@code true} si le personnage est entré
     */
    public boolean welcomeCharacter(Character character, Building target) {
        try {
            placeCharacter(character, target);
            return true;
        } catch (VillageRuleException e) {
            logEvent(EventType.WARNING, "Accueil refusé : " + e.getMessage());
            return false;
        }
    }

    /**
     * Place un personnage dans un bâtiment du village.
     *
     * @param character personnage à accueillir
     * @param target bâtiment de destination
     * @throws VillageRuleException si l'accueil est refusé
     */
    public void placeCharacter(Character character, Building target) throws VillageRuleException {
        String reason = getWelcomeRejectionReason(character, target);
        if (reason != null) {
            throw new VillageRuleException(reason);
        }
        if (!character.moveTo(target)) {
            throw new VillageRuleException(character.getName() + " n'a pas pu entrer dans " + target.getName());
        }
    }

    /**
     * @param character personnage à accueillir
     * @param target bâtiment de destination
     * @return la raison du refus, ou {@code null} si l'accueil est possible
     */
    public String getWelcomeRejectionReason(Character character, Building target) {
        if (character == null || target == null) return "Personnage ou bâtiment invalide";
        if (!buildings.contains(target)) return target.getName() + " ne fait pas partie du village";
        if (character.getCurrentBuilding() == null && !hasRoomForNewCharacter()) {
            return "Capacité d'accueil maximale du village atteinte (" + maxCapacity + ")";
        }
        return target.getRejectionReason(character);
    }

    /** @return {@code true} s'il reste de la place pour un nouveau personnage dans le village */
    public boolean hasRoomForNewCharacter() {
        return getTotalCharacterCount() < maxCapacity;
    }

    /** @return le nombre de personnages présents dans le village */
    public int getTotalCharacterCount() {
        int count = 0;
        for (Building b : buildings) {
            count += b.numberOfCharacters();
        }
        return count;
    }

    /** @return tous les personnages du village */
    public List<Character> getAllCharacters() {
        List<Character> all = new ArrayList<>();
        for (Building b : buildings) {
            all.addAll(b.getCharacters());
        }
        return all;
    }

    // vue batiment -> personnages pour l'IHM, dans l'ordre de construction
    /** @return les personnages de chaque bâtiment, dans l'ordre de construction */
    public Map<Building, List<Character>> getCharactersByBuilding() {
        Map<Building, List<Character>> view = new LinkedHashMap<>();
        for (Building b : buildings) {
            view.put(b, List.copyOf(b.getCharacters()));
        }
        return view;
    }

    /**
     * @param type type de bâtiment recherché
     * @param <T> type de bâtiment
     * @return les bâtiments de ce type
     */
    public <T extends Building> List<T> getBuildingsOfType(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Building b : buildings) {
            if (type.isInstance(b)) {
                result.add(type.cast(b));
            }
        }
        return result;
    }

    /** @return les réserves du village */
    public List<Storage> getStorages() {
        return getBuildingsOfType(Storage.class);
    }

    /** @return la tour de l'horloge, si elle est construite */
    public Optional<ClockTower> getClockTower() {
        return getBuildingsOfType(ClockTower.class).stream().findFirst();
    }

    /** @return la magie de Noël totale du village */
    public int getTotalChristmasMagic() {
        return ClockTower.getInstance().calculateTotalMagic(this);
    }

    /** @return la superficie déjà occupée en m² */
    public int getUsedArea() {
        int sum = 0;
        for (Building b : buildings) {
            sum += b.getArea();
        }
        return sum;
    }

    /** @return la superficie encore disponible en m² */
    public int getRemainingArea() {
        return maxArea - getUsedArea();
    }

    /** @return la colonie de loups-garous */
    public LycanthropeColony getLycanthropeColony() {
        return lycanthropeColony;
    }

    /** @return le Père Noël */
    public SantaClaus getSantaClaus() {
        return santaClaus;
    }

    /** @return la superficie maximale du village en m² */
    public int getMaxArea() {
        return maxArea;
    }

    /** @return le nombre maximum de personnages */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /** @return les bâtiments du village (lecture seule) */
    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    /** @return le bus d'événements du journal */
    public SimulationEventBus getEventBus() {
        return eventBus;
    }

    private void logEvent(EventType type, String message) {
        if (eventBus != null) {
            eventBus.log(type, message);
        }
    }
}
