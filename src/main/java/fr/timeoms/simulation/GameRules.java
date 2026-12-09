package fr.timeoms.simulation;

/**
 * Seuils de fin de partie et budget du Père Noël, regroupés ici pour équilibrer sans toucher au moteur.
 *
 * @param victoryMagicThreshold magie totale à atteindre pour lancer la tournée
 * @param defeatMagicThreshold magie totale sous laquelle la partie est perdue
 * @param maxActionsPerTurn nombre d'actions du Père Noël par tour
 */
public record GameRules(int victoryMagicThreshold, int defeatMagicThreshold, int maxActionsPerTurn) {

    /**
     * Vérifie que le seuil de défaite est sous celui de victoire et qu'il y a au moins une action par tour.
     *
     * @throws IllegalArgumentException si une règle est incohérente
     */
    public GameRules {
        if (defeatMagicThreshold >= victoryMagicThreshold) {
            throw new IllegalArgumentException("Le seuil de défaite doit être inférieur au seuil de victoire");
        }
        if (maxActionsPerTurn <= 0) {
            throw new IllegalArgumentException("Le Père Noël doit avoir au moins une action par tour");
        }
    }

    // partie sans fin, pratique pour les tests du moteur
    /** @return des règles sans victoire ni défaite possibles, avec 4 actions par tour */
    public static GameRules sandbox() {
        return new GameRules(Integer.MAX_VALUE, -1, 4);
    }
}
