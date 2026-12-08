package fr.timeoms.simulation;

/**
 * Récapitulatif affiché dans le dialogue de fin de partie.
 */
public record GameSummary(
        GameState state,
        int turns,
        String villageTime,
        int totalChristmasMagic,
        int characterCount,
        int grimEncounters
) {}
