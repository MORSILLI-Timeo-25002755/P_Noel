/**
 * Colonie de lycanthropes ({@link fr.timeoms.colony.LycanthropeColony}), avancée à chaque tour par le moteur.
 * <p>
 * Patron <b>Mediator</b> pour les hurlements ({@link fr.timeoms.characters.creatures.HowlMediator}),
 * <b>Factory</b> pour les louveteaux ({@link fr.timeoms.characters.creatures.CubFactory}).
 * Les meutes sont lues dans les enclos, ce qui évite de tenir une seconde liste à jour.
 */
package fr.timeoms.colony;
