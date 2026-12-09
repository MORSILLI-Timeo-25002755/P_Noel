package fr.timeoms.santa;

import java.util.ArrayList;
import java.util.List;

import fr.timeoms.characters.Character;
import fr.timeoms.characters.Creature;
import fr.timeoms.characters.Humanoid;
import fr.timeoms.characters.creatures.LivingSnowman;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.NorthernSpirit;
import fr.timeoms.characters.creatures.Reindeer;
import fr.timeoms.characters.humanoids.ChristmasFairy;
import fr.timeoms.characters.humanoids.Elf;
import fr.timeoms.characters.humanoids.PostalElf;
import fr.timeoms.characters.humanoids.VisitorChild;

/**
 * Fiche d'un personnage pour les tableaux JavaFX : tout est déjà mis en texte ici,
 * la vue n'a plus qu'à afficher les colonnes.
 *
 * @param character      personnage décrit
 * @param name           nom
 * @param species        espèce lisible (Lutin, Renne...)
 * @param kind           Humanoïde ou Créature
 * @param gender         genre lisible
 * @param age            âge
 * @param state          Repos ou Activité
 * @param hungriness     faim (0 à 100)
 * @param tiredness      fatigue (0 à 100)
 * @param christmasMagic magie de Noël (0 à 1000)
 * @param location       bâtiment où il se trouve, ou "-"
 * @param badges         particularités (farceur, affamé, épuisé...)
 */
public record CharacterReport(
        Character character,
        String name,
        String species,
        String kind,
        String gender,
        int age,
        String state,
        int hungriness,
        int tiredness,
        int christmasMagic,
        String location,
        List<String> badges
) {
    /** Copie défensive de la liste des badges. */
    public CharacterReport {
        badges = badges == null ? List.of() : List.copyOf(badges);
    }

    /**
     * Prépare la fiche d'un personnage pour les tableaux.
     *
     * @param c le personnage à décrire
     * @return sa fiche, déjà mise en texte
     */
    public static CharacterReport of(Character c) {
        return new CharacterReport(
                c,
                c.getName(),
                speciesOf(c),
                kindOf(c),
                c.getGender().getDisplayName(),
                c.getAge(),
                c.isResting() ? "Repos" : "Activité",
                c.getHungriness(),
                c.getTiredness(),
                c.getChristmasMagic(),
                c.getCurrentBuilding() == null ? "-" : c.getCurrentBuilding().getName(),
                badgesOf(c)
        );
    }

    // Character est scelle : le switch est exhaustif sans default
    /**
     * @param c le personnage
     * @return « Humanoïde » ou « Créature »
     */
    public static String kindOf(Character c) {
        return switch (c) {
            case Humanoid h -> "Humanoïde";
            case Creature cr -> "Créature";
        };
    }

    /**
     * @param c le personnage
     * @return son espèce en français
     */
    public static String speciesOf(Character c) {
        return switch (c) {
            case PostalElf p -> "Elfe postier";
            case Elf e -> "Lutin";
            case ChristmasFairy f -> "Fée de Noël";
            case VisitorChild v -> "Enfant visiteur";
            case Reindeer r -> "Renne";
            case NorthernSpirit n -> "Esprit du Nord";
            case LivingSnowman s -> "Bonhomme de neige";
            case Lycanthrope l -> "Lycanthrope";
            default -> c.getClass().getSimpleName();
        };
    }

    // les regles speciales visibles d'un coup d'oeil dans le panneau d'inspection
    private static List<String> badgesOf(Character c) {
        List<String> badges = new ArrayList<>();
        if (c instanceof VisitorChild) {
            badges.add("Magie x" + VisitorChild.MAGIC_MULTIPLIER);
        }
        if (c instanceof Elf elf && elf.isPrankster()) {
            badges.add("Farceur (" + elf.getPranksterTurnsRemaining() + " tours)");
        }
        if (c instanceof LivingSnowman snowman && snowman.getIndoorTurns() > 0) {
            badges.add("Intérieur " + snowman.getIndoorTurns() + "/" + LivingSnowman.MAX_INDOOR_TURNS);
        }
        if (c instanceof Lycanthrope lycan) {
            badges.add(lycan.isSolitary() ? "Solitaire" : "Rang " + lycan.getRank());
            if (lycan.isHumanForm()) {
                badges.add("Forme humaine");
            }
        }
        if (c.isNoisy()) {
            badges.add("Bruyant");
        }
        if (c.getHungriness() >= Character.MAX_HUNGRINESS) {
            badges.add("Affamé");
        }
        if (c.isExhausted()) {
            badges.add("Épuisé");
        }
        return badges;
    }
}
