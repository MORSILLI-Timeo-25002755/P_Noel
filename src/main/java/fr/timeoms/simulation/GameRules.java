package fr.timeoms.simulation;

/**
 * Seuils de fin de partie et budget du Père Noël, regroupés ici pour équilibrer sans toucher au moteur.
 *
 * @param victoryMagicThreshold magie totale à atteindre pour lancer la tournée
 * @param defeatMagicThreshold magie totale sous laquelle la partie est perdue
 * @param maxActionsPerTurn nombre d'actions du Père Noël par tour
 */
public record GameRules(int victoryMagicThreshold, int defeatMagicThreshold, int maxActionsPerTurn) {

    public GameRules {
        if (defeatMagicThreshold >= victoryMagicThreshold) {
            throw new IllegalArgumentException("Le seuil de défaite doit être inférieur au seuil de victoire");
        }
        if (maxActionsPerTurn <= 0) {
            throw new IllegalArgumentException("Le Père Noël doit avoir au moins une action par tour");
        }
    }

    // partie sans fin, pratique pour les tests du moteur
    public static GameRules sandbox() {
        return new GameRules(Integer.MAX_VALUE, -1, 4);
    }
}
