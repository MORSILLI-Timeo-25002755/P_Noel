package fr.timeoms.simulation;

/**
 * Récapitulatif affiché dans le dialogue de fin de partie.
 *
 * @param state               victoire ou défaite
 * @param turns               nombre de tours joués
 * @param villageTime         heure du village à la fin
 * @param totalChristmasMagic magie de Noël totale à la fin
 * @param characterCount      personnages restants
 * @param grimEncounters      nombre de rencontres funèbres
 */
public record GameSummary(
        GameState state,
        int turns,
        String villageTime,
        int totalChristmasMagic,
        int characterCount,
        int grimEncounters
) {}
