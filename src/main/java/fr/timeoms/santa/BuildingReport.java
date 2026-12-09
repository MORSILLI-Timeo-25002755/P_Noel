package fr.timeoms.santa;

import java.util.List;
import java.util.Map;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.ClockTower;
import fr.timeoms.buildings.Confectionery;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.buildings.DormitoryChalet;
import fr.timeoms.buildings.Enclosure;
import fr.timeoms.buildings.MagicSchool;
import fr.timeoms.buildings.Playground;
import fr.timeoms.buildings.PostOffice;
import fr.timeoms.buildings.SantaHouse;
import fr.timeoms.buildings.Storage;
import fr.timeoms.buildings.ToyShop;
import fr.timeoms.buildings.Workshop;
import fr.timeoms.characters.Character;
import fr.timeoms.foods.Food;

/**
 * Fiche d'inspection d'un bâtiment, lue par le panneau JavaFX (pas de println dans le modèle).
 *
 * @param building        bâtiment décrit
 * @param name            nom du bâtiment
 * @param type            nom de la classe (Workshop, Storage...)
 * @param typeLabel       type lisible par le joueur (Atelier, Réserve...)
 * @param details         ligne propre au type (heure, genre du dortoir, espèce de l'enclos...)
 * @param area            superficie en m²
 * @param capacity        nombre maximum d'occupants
 * @param occupants       nombre d'occupants actuels
 * @param open            bâtiment ouvert ou fermé
 * @param cleanliness     degré de propreté
 * @param maintainable    {@code true} si le Père Noël peut l'entretenir
 * @param characters      occupants du bâtiment
 * @param stocks          stock par nourriture (vide si ce n'est pas une réserve)
 * @param maxStockPerFood stock maximum par nourriture, 0 si ce n'est pas une réserve
 */
public record BuildingReport(
        Building building,
        String name,
        String type,
        String typeLabel,
        String details,
        int area,
        int capacity,
        int occupants,
        boolean open,
        DegreeCleanliness cleanliness,
        boolean maintainable,
        List<Character> characters,
        Map<Food, Integer> stocks,
        int maxStockPerFood
) {
    /** Copie défensive des listes et tables : jamais de valeur nulle. */
    public BuildingReport {
        characters = characters == null ? List.of() : List.copyOf(characters);
        stocks = stocks == null ? Map.of() : Map.copyOf(stocks);
    }

    /**
     * Prépare la fiche d'inspection d'un bâtiment.
     *
     * @param building le bâtiment à décrire
     * @return la fiche, avec les stocks si c'est une réserve
     */
    public static BuildingReport of(Building building) {
        Storage storage = building instanceof Storage s ? s : null;
        return new BuildingReport(
                building,
                building.getName(),
                building.getClass().getSimpleName(),
                typeLabelOf(building),
                detailsOf(building),
                building.getArea(),
                building.getCapacity(),
                building.numberOfCharacters(),
                building.isOpen(),
                building.getIndicator(),
                building.isMaintainable(),
                List.copyOf(building.getCharacters()),
                storage == null ? Map.of() : storage.getStocks(),
                storage == null ? 0 : storage.getMaxQuantityPerFood()
        );
    }

    /** @return vrai si le bâtiment est une réserve */
    public boolean isStorage() {
        return building instanceof Storage;
    }

    /** @return l'état de propreté en texte, ou « Sans entretien » si le bâtiment ne se salit pas */
    public String cleanlinessLabel() {
        return maintainable ? cleanliness.getDisplayName() : "Sans entretien";
    }

    /**
     * @param building le bâtiment
     * @return son type en français pour l'affichage
     */
    public static String typeLabelOf(Building building) {
        return switch (building) {
            case SantaHouse h -> "Maison du Père Noël";
            case ClockTower t -> "Tour de l'horloge";
            case DormitoryChalet d -> "Chalet dortoir";
            case Enclosure e -> "Enclos";
            case Confectionery c -> "Confiserie";
            case Workshop w -> "Atelier";
            case PostOffice p -> "Bureau de poste";
            case MagicSchool m -> "École de magie";
            case ToyShop t -> "Boutique de jouets";
            case Playground p -> "Aire de jeux";
            case Storage s -> "Réserve";
            default -> building.getClass().getSimpleName();
        };
    }

    // ce qui decide qui peut entrer : genre du chalet, espece et meute de l'enclos
    private static String detailsOf(Building building) {
        if (building instanceof DormitoryChalet && !building.getCharacters().isEmpty()) {
            return "Genre : " + building.getCharacters().iterator().next().getGender().getDisplayName();
        }
        if (building instanceof Enclosure enclosure && !enclosure.getCharacters().isEmpty()) {
            String species = CharacterReport.speciesOf(enclosure.getCharacters().iterator().next());
            return enclosure.getPack()
                    .map(pack -> species + " · " + pack.getName())
                    .orElse(species);
        }
        if (building instanceof ClockTower clock) {
            return clock.getFormattedTime();
        }
        return "";
    }
}
