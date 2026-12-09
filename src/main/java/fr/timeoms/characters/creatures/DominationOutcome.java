package fr.timeoms.characters.creatures;

/** Résultat d'une tentative de domination : interdite, réussie ou échouée. */
public enum DominationOutcome {
    /** Tentative interdite par les règles de la meute. */
    NOT_ALLOWED,
    /** L'agresseur domine la cible et prend son rang s'il est meilleur. */
    SUCCESS,
    /** La cible résiste, l'agresseur perd de l'impétuosité. */
    FAILURE
}
