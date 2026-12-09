package fr.timeoms.colony;

import java.util.List;

import fr.timeoms.buildings.Enclosure;
import fr.timeoms.characters.creatures.Lycanthrope;
import fr.timeoms.characters.creatures.Pack;

/**
 * Fiche d'une meute pour l'onglet Colonie : tout est mis en texte ici, la vue ne fait qu'afficher.
 *
 * @param pack          la meute décrite
 * @param name          nom de la meute
 * @param enclosure     enclos où elle vit
 * @param size          nombre de membres
 * @param totalStrength force cumulée des membres
 * @param alphaMale     description du mâle α, ou "-" s'il n'y en a pas
 * @param alphaFemale   description de la femelle α, ou "-"
 * @param members       membres rangés de α à ω
 */
public record PackReport(
        Pack pack,
        String name,
        String enclosure,
        int size,
        int totalStrength,
        String alphaMale,
        String alphaFemale,
        List<Lycanthrope> members
) {
    /** Copie la liste des membres ({@code null} devient une liste vide). */
    public PackReport {
        members = members == null ? List.of() : List.copyOf(members);
    }

    /**
     * @param pack      meute à décrire
     * @param enclosure enclos de la meute (peut être null)
     * @return la fiche de la meute
     */
    public static PackReport of(Pack pack, Enclosure enclosure) {
        return new PackReport(pack, pack.getName(),
                enclosure == null ? "-" : enclosure.getName(),
                pack.size(), pack.getTotalStrength(),
                describeAlpha(pack.getAlphaMale()), describeAlpha(pack.getAlphaFemale()),
                pack.getMembersByRank());
    }

    /**
     * @param lycan lycanthrope α (peut être null)
     * @return nom, âge, force et niveau, ou "-"
     */
    public static String describeAlpha(Lycanthrope lycan) {
        if (lycan == null) {
            return "-";
        }
        return lycan.getName() + " · " + lycan.getAgeCategory().getDisplayName()
                + " · force " + lycan.getStrength() + " · niveau " + lycan.getLevel();
    }
}
