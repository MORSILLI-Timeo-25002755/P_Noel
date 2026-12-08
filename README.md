# Village du Père Noël

Simulation en Java 25 + JavaFX 27 : gérer le village du Père Noël (bâtiments, personnages, magie de Noël)
et lancer la tournée avant que la magie ne s'éteigne.

## Lancer

```bash
mvn javafx:run                      # application
mvn clean test                      # tests JUnit 5 (headless, sans fenêtre)
mvn javadoc:javadoc                 # Javadoc dans target/reports/apidocs
```

## Architecture (MVC)

| Couche | Packages | Dépend de JavaFX ? |
|---|---|---|
| Modèle | `buildings`, `characters`, `foods`, `events`, `santa`, `village`, `simulation` | non (vérifié par `ArchitectureTest`) |
| Vue | `resources/fr/timeoms/ui/main.fxml`, `style.css` | oui |
| Contrôleur | `controller` (`MainController`, `SimulationTimeline`), `ui` (`SantaVillageApp`) | oui |

Le modèle ne fait jamais de `System.out` ni de `Scanner` : tout passe par le `SimulationEventBus`,
que le contrôleur écoute pour remplir le journal.

## Design patterns

- **MVC** : modèle pur Java, vue FXML, contrôleurs JavaFX.
- **Observer** : `SimulationEventBus` (journal d'événements) et `ITurnListener` (rafraîchissement des vues à chaque tour).
- **Singleton** : `SantaClaus`, `SantaHouse`, `ClockTower` (un seul exemplaire dans le village).
- **Template Method** : `Building.performAutomaticActivities` fixe le déroulé, chaque bâtiment redéfinit `executeBuildingActivities`.
- **Factory** : `VillageInitializer.createDefaultVillage` construit le village de départ (11 types de bâtiments, 8 types de personnages).
- **State** : `SimulationPhase` (SIMULATION / PLAYER_TURN / GAME_OVER) et `GameState` (RUNNING / VICTORY / DEFEAT).

## Déroulé d'un tour

`SimulationEngine.nextTurn()` : horloge (+4 h, saison des amours) → faim, lutins farceurs, fonte des bonshommes de neige
→ activités automatiques des bâtiments → salissure → réapprovisionnement des réserves → sons → rencontres funèbres
→ vérification victoire / défaite → tour du Père Noël (4 actions).

Complexité d'un tour : O(P + B) avec P personnages et B bâtiments, chaque personnage et chaque bâtiment
n'est parcouru qu'un nombre constant de fois. Le tour est synchrone et rapide, il peut donc tourner sur le
thread JavaFX sans figer la fenêtre (`SimulationEngineTest` vérifie 100 tours en moins de 500 ms).

## Tester la simulation

- Le moteur ne connaît pas JavaFX : les tests appellent directement `nextTurn()` avec un `Random` injecté
  (`FixedRandom` à 0.0 pour forcer tous les événements, 0.99 pour n'en déclencher aucun).
- La `Timeline` JavaFX (`SimulationTimeline`) ne fait qu'appeler `nextTurn()` : elle se vérifie à la main avec
  `mvn javafx:run` (bouton *Tour suivant*, *Lecture auto*, dialogue de fin de partie).
- L'équilibrage (victoire 3850 / défaite 2000, départ ≈ 3000) a été calibré en simulant 300 parties headless.

## Reste à faire

- Colonie de lycanthropes : #20 à #27 (meutes, rangs, hurlements…), points d'accroche laissés en `TODO`.
- Interface complète : #28 à #31 (carte des bâtiments, panneau d'inspection, actions du Père Noël).
