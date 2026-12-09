# Village du Père Noël

[![CI](https://github.com/MORSILLI-Timeo-25002755/P_Noel/actions/workflows/ci.yml/badge.svg)](https://github.com/MORSILLI-Timeo-25002755/P_Noel/actions/workflows/ci.yml)

Simulation en Java 25 + JavaFX 27 : gérer le village du Père Noël (bâtiments, personnages, magie de Noël)
et lancer la tournée avant que la magie ne s'éteigne.

## Lancer

```bash
mvn javafx:run                      # application
mvn clean test                      # tests JUnit 5 (headless, sans fenêtre)
mvn verify                          # tests + couverture JaCoCo (target/site/jacoco/index.html, seuil 85 %)
mvn javadoc:javadoc                 # Javadoc dans target/reports/apidocs
```

Sous Eclipse : *File > Import > Existing Maven Projects* (`.project` et `.classpath` fournis).
L'intégration continue (GitHub Actions) relance `mvn verify` et la Javadoc à chaque push et PR.

## Documentation

- [Étude de conception](docs/conception.md) : besoin, MVC, diagramme de classes, patterns, concepts Java, complexité
- [Manuel d'utilisation](docs/manuel-utilisation.md) : installation et 6 scénarios pas à pas
- [Clôture du projet](docs/cloture.md) : synthèse, bilan technique, problèmes, écarts, améliorations
- [Sources](docs/sources.md) : sujets, documentations, historique des prompts
- Sujets : [`docs/sujet/`](docs/sujet)

## Architecture (MVC)

| Couche | Packages | Dépend de JavaFX ? |
|---|---|---|
| Modèle | `buildings`, `characters`, `colony`, `foods`, `events`, `santa`, `village`, `simulation`, `util` | non (vérifié par `ArchitectureTest`) |
| Vue | `resources/fr/timeoms/ui/main.fxml`, `style.css` | oui |
| Contrôleur | `controller` (`MainController`, `SimulationTimeline`, `BuildingCard`, `InspectionPanel`, `CharacterTable`, `TransferDialog`, `ColonyView`, `JournalExportTask`), `ui` (`SantaVillageApp`) | oui |

Le modèle ne fait jamais de `System.out` ni de `Scanner` : tout passe par le `SimulationEventBus`,
que le contrôleur écoute pour remplir le journal.

## Design patterns

- **MVC** : modèle pur Java, vue FXML, contrôleurs JavaFX.
- **Observer** : `SimulationEventBus` (journal d'événements) et `ITurnListener` (rafraîchissement des vues à chaque tour).
- **Singleton** : `SantaClaus`, `SantaHouse`, `ClockTower` (un seul exemplaire dans le village).
- **Template Method** : `Building.performAutomaticActivities` fixe le déroulé, chaque bâtiment redéfinit `executeBuildingActivities`.
- **Factory** : `VillageInitializer.createDefaultVillage` construit le village de départ (11 types de bâtiments, 8 types de personnages), `CubFactory` crée les louveteaux.
- **Mediator** : `HowlMediator`, les lycanthropes ne se connaissent pas et hurlent tous par lui (réponses de meute en O(N), sans boucle).
- **State** : `SimulationPhase` (SIMULATION / PLAYER_TURN / GAME_OVER) et `GameState` (RUNNING / VICTORY / DEFEAT).

## Déroulé d'un tour

`SimulationEngine.nextTurn()` : horloge (+4 h, saison des amours) → faim, lutins farceurs, fonte des bonshommes de neige
→ activités automatiques des bâtiments → salissure → réapprovisionnement des réserves → sons → rencontres funèbres
→ colonie de lycanthropes → vérification victoire / défaite → tour du Père Noël (4 actions).

La colonie (`LycanthropeColony.advanceColonyTurn`) enchaîne les 6 étapes du sujet : nouvelles meutes, reproduction
au début de la saison des amours, évolution de la hiérarchie (dominations, perte de rang, ω, dispersion),
vieillissement, hurlements et transformations en humain. Les index de `Pack` (rang × sexe, force totale)
répondent en O(1), une passe sur la meute reste en O(n).

Complexité d'un tour : O(P + B) avec P personnages et B bâtiments, chaque personnage et chaque bâtiment
n'est parcouru qu'un nombre constant de fois. Le tour est synchrone et rapide, il peut donc tourner sur le
thread JavaFX sans figer la fenêtre (`SimulationEngineTest` vérifie 100 tours en moins de 500 ms).

## Tester la simulation

- Le moteur ne connaît pas JavaFX : les tests appellent directement `nextTurn()` avec un `Random` injecté
  (`FixedRandom` à 0.0 pour forcer tous les événements, 0.99 pour n'en déclencher aucun).
- La `Timeline` JavaFX (`SimulationTimeline`) ne fait qu'appeler `nextTurn()` : elle se vérifie à la main avec
  `mvn javafx:run` (bouton *Intervalle suivant*, *Lecture auto*, dialogue de fin de partie).
- Tout ce que l'IHM affiche est calculé dans le modèle et testé en JUnit : `VillageStatus` (barre de statut),
  `BuildingReport` / `CharacterReport` (carte et inspection), `getMaintenanceRefusal` / `getTransferRefusal`
  (boutons grisés et raisons). Les contrôleurs ne font que recopier ces valeurs dans les composants.
- L'équilibrage (victoire 3850 / défaite 2000, départ ≈ 3000) a été calibré en simulant 300 parties headless,
  puis revérifié avec la colonie (environ 28 % de victoires sans aucune action du joueur).

## Concepts Java du barème

Héritage et classes abstraites (`Character`, `Building`), interfaces, type scellé (`Character permits Humanoid, Creature`),
généricité (`TurnHistory<T>`, `Sorting.mergeSort`), collections et itérateur maison (`TurnHistory`), exception métier
(`VillageRuleException`), thread (`JournalExportTask`, export du journal hors du thread JavaFX) et tri fusion
(hiérarchie des meutes, classement de la colonie). Le détail est dans l'[étude de conception](docs/conception.md#4-concepts-java-utilisés).
