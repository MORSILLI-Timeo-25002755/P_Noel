package fr.timeoms.events;

/** Type d'événement du journal de la simulation. */
public enum EventType {
    INFO("Info"),
    WARNING("Alerte"),
    ERROR("Erreur"),
    GRIM_ENCOUNTER("Rencontre funèbre"),
    HOWL("Hurlement"),
    NEW_TURN("Nouveau tour"),
    VICTORY("Victoire"),
    DEFEAT("Défaite"),
    SIMULATION_STARTED("Nouvelle partie"),
    SIMULATION_STOPPED("Fin de simulation");

    private final String displayName;

    EventType(String displayName) {
        this.displayName = displayName;
    }

    /** @return le nom affiché dans l'interface */
    public String getDisplayName() {
        return displayName;
    }
}
