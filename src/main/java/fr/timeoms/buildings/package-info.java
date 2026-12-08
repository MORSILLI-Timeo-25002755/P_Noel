/**
 * Bâtiments du village : socle {@link fr.timeoms.buildings.Building}, contraintes d'accueil et entretien.
 * <p>
 * Patron <b>Template Method</b> : {@code performAutomaticActivities} fixe le déroulé d'un tour
 * et chaque bâtiment redéfinit {@code executeBuildingActivities}. Patron <b>Singleton</b> pour
 * {@link fr.timeoms.buildings.SantaHouse} et {@link fr.timeoms.buildings.ClockTower}, bâtiments uniques.
 */
package fr.timeoms.buildings;
