package fr.timeoms.village;

/**
 * Levée quand une construction ou un accueil enfreint une règle du village
 * (superficie, capacité d'accueil, bâtiment unique, bâtiment plein...).
 * Exception vérifiée : l'appelant est obligé de prévoir le refus.
 */
public class VillageRuleException extends Exception {

    /**
     * @param reason raison du refus, déjà lisible par le joueur
     */
    public VillageRuleException(String reason) {
        super(reason);
    }
}
