package fr.timeoms.events;

import java.time.Instant;

/**
 * Événement du journal de la partie.
 *
 * @param type type de l'événement
 * @param message texte affiché dans le journal
 * @param timestamp instant où l'événement s'est produit
 */
public record SimulationEvent(EventType type, String message, Instant timestamp) {}