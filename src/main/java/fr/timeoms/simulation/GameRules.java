package fr.timeoms.simulation;

// seuils de fin de partie et budget du Pere Noel, regroupes ici pour equilibrer sans toucher au moteur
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
