package fr.timeoms.santa;

import java.util.List;

import fr.timeoms.buildings.Building;
import fr.timeoms.buildings.DegreeCleanliness;
import fr.timeoms.characters.Character;

/**
 * Fiche d'inspection d'un bâtiment, lue par le panneau JavaFX (pas de println dans le modèle).
 */
public record BuildingReport(
        String name,
        String type,
        int area,
        int capacity,
        int occupants,
        boolean open,
        DegreeCleanliness cleanliness,
        boolean maintainable,
        List<Character> characters
) {
    public BuildingReport {
        characters = characters == null ? List.of() : List.copyOf(characters);
    }

    // TODO ajouter la meute et les solitaires de l'enclos quand Pack (#22) sera fait
    public static BuildingReport of(Building building) {
        return new BuildingReport(
                building.getName(),
                building.getClass().getSimpleName(),
                building.getArea(),
                building.getCapacity(),
                building.numberOfCharacters(),
                building.isOpen(),
                building.getIndicator(),
                building.isMaintainable(),
                List.copyOf(building.getCharacters())
        );
    }
}
