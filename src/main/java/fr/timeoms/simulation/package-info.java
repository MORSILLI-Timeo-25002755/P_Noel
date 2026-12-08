/**
 * Moteur temporel par tours ({@link fr.timeoms.simulation.SimulationEngine}).
 * <p>
 * Patron <b>State</b> léger avec {@link fr.timeoms.simulation.SimulationPhase} et
 * {@link fr.timeoms.simulation.GameState}, <b>Observer</b> avec {@link fr.timeoms.simulation.ITurnListener}.
 * Un tour est une passe synchrone en O(nombre de personnages + nombre de bâtiments).
 */
package fr.timeoms.simulation;
