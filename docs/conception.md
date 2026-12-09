# Étude de conception – Village du Père Noël

Projet de Qualité de développement (BUT Informatique S3, IUT d'Aix-Marseille).
Équipe : Lohann Balbas, Timeo Morsilli, Matteo Yanni.

## 1. Le besoin

Le sujet regroupe deux TD :

- **TD3 – Village du Père Noël** : un village avec une superficie et une capacité d'accueil maximales,
  des bâtiments (chalets dortoirs, enclos, confiserie, atelier, bureau de poste, école de magie,
  boutique de jouets, aire de jeux, réserves, maison du Père Noël, tour de l'horloge) et des personnages
  (lutins, elfes postiers, fées, enfants visiteurs, rennes, esprits du Nord, bonshommes de neige
  vivants, lycanthropes). Les personnages ont faim, se fatiguent et produisent de la magie de Noël.
  Le Père Noël gère le village avec un nombre limité d'actions.
- **TD4 – Colonie de lycanthropes** : des meutes avec un couple α, une hiérarchie grecque (α … ω),
  la domination, la reproduction pendant la saison des amours, les solitaires, les hurlements et
  la transformation en humain.

Nous avons choisi d'en faire **un jeu** : à chaque tour, le village vit tout seul, puis le joueur
(le Père Noël) dispose de 4 actions. La partie est gagnée quand la magie de Noël totale atteint le
seuil de la tournée (3850). Elle est perdue si la magie tombe sous 2000.

## 2. Architecture

### 2.1 MVC

| Couche | Paquetages | Rôle |
|---|---|---|
| Modèle | `buildings`, `characters`, `colony`, `events`, `foods`, `santa`, `simulation`, `util`, `village` | Toutes les règles du jeu, en Java pur |
| Vue | `resources/fr/timeoms/ui/main.fxml`, `style.css` | Mise en page FXML et thème |
| Contrôleur | `controller`, `ui` | Lien entre les composants JavaFX et le modèle |

**Règle d'architecture** : le modèle n'importe jamais JavaFX et n'écrit jamais dans la console.
Elle est vérifiée par `ArchitectureTest`, qui échoue dans le cas contraire. Cette règle permet de
tester toute la simulation avec JUnit sans ouvrir de fenêtre.

Le modèle prépare aussi tout ce que l'IHM affiche : `VillageStatus` pour la barre de statut,
`BuildingReport` et `CharacterReport` pour les cartes et les tableaux, `PackReport` pour l'onglet
Colonie, et les raisons de refus pour les boutons grisés. Les contrôleurs ne font que recopier
ces valeurs.

### 2.2 Diagramme de classes (simplifié)

```mermaid
classDiagram
    direction LR
    class Character {
        <<abstract sealed>>
        -int hungriness
        -int tiredness
        -int christmasMagic
        +moveTo(Building) boolean
        +eat(Food) boolean
        +rest()
    }
    class Humanoid { <<abstract non-sealed>> }
    class Creature { <<abstract non-sealed>> }
    Character <|-- Humanoid
    Character <|-- Creature
    Humanoid <|-- Elf
    Humanoid <|-- PostalElf
    Humanoid <|-- ChristmasFairy
    Humanoid <|-- VisitorChild
    Creature <|-- Reindeer
    Creature <|-- NorthernSpirit
    Creature <|-- LivingSnowman
    Creature <|-- Lycanthrope

    class Workable { <<interface>> }
    class Entertainable { <<interface>> }
    class FantasticBeing { <<interface>> }
    Elf ..|> Workable
    ChristmasFairy ..|> FantasticBeing
    VisitorChild ..|> Entertainable
    Lycanthrope ..|> FantasticBeing

    class Building {
        <<abstract>>
        +performAutomaticActivities()
        #executeBuildingActivities()
    }
    class IMaintenable { <<interface>> }
    Building <|-- DormitoryChalet
    Building <|-- Enclosure
    Building <|-- Workshop
    Building <|-- Storage
    Building <|-- SantaHouse
    Building <|-- ClockTower
    Workshop ..|> IMaintenable
    Building "1" o-- "*" Character : occupants

    class Pack {
        -Set~Lycanthrope~ members
        -EnumMap rankIndex
        +createHierarchy()
    }
    Enclosure "1" o-- "0..1" Pack
    Pack "1" o-- "*" Lycanthrope
    Pack --> AlphaCouple
    Lycanthrope --> HowlMediator : hurle via

    class SantaVillage {
        -List~Building~ buildings
        +placeBuilding(Building)
        +placeCharacter(Character, Building)
    }
    SantaVillage "1" *-- "*" Building
    SantaVillage --> SantaClaus
    SantaVillage --> LycanthropeColony
    class SimulationEngine {
        -TurnHistory~Integer~ magicHistory
        +nextTurn()
        +checkGameState() GameState
    }
    SimulationEngine --> SantaVillage
    SimulationEngine --> SimulationEventBus
    SimulationEngine ..> ITurnListener : notifie
```

### 2.3 Déroulé d'un tour

`SimulationEngine.nextTurn()` fait une passe synchrone :

1. l'horloge avance de 4 h (la saison des amours revient tous les 3 jours) ;
2. les personnages ont faim, certains lutins deviennent farceurs et les bonshommes de neige fondent en intérieur ;
3. chaque bâtiment exécute ses activités automatiques (repos, repas, travail, magie, jeux) ;
4. les bâtiments occupés se salissent et les réserves se remplissent au hasard ;
5. des sons sont émis et les rencontres funèbres sont résolues ;
6. la colonie avance : nouvelles meutes, reproduction, hiérarchie, vieillissement, hurlements, transformations ;
7. la victoire ou la défaite est vérifiée, puis le Père Noël récupère ses 4 actions.

Le tour ne bloque jamais : pas de `while(true)` ni de `Thread.sleep`. C'est le bouton
« Intervalle suivant » ou la `Timeline` de la lecture auto qui l'appelle. 100 tours prennent
moins de 500 ms, ce qu'un test vérifie.

## 3. Modèles de conception

| Modèle | Où | Pourquoi |
|---|---|---|
| MVC | tout le projet | Tester le modèle sans fenêtre et changer la vue sans toucher aux règles |
| Observer | `SimulationEventBus`, `ITurnListener` | Le modèle prévient le journal et les vues sans les connaître |
| Singleton | `SantaClaus`, `SantaHouse`, `ClockTower` | Le sujet n'en veut qu'un seul exemplaire (un `resetInstance()` sert aux tests) |
| Template Method | `Building.performAutomaticActivities` / `executeBuildingActivities` | Même déroulé pour tous les bâtiments (propreté, ouverture), seule l'activité change |
| Factory | `VillageInitializer`, `CubFactory` | Construire le village de départ ou une portée de louveteaux en un seul endroit |
| Mediator | `HowlMediator` | Les lycanthropes ne se connaissent pas : ils hurlent via le médiateur, ce qui évite les références croisées |
| State | `SimulationPhase`, `GameState` | Ce qu'on a le droit de faire dépend de la phase (simulation, tour du joueur, partie finie) |

## 4. Concepts Java utilisés

| Concept | Exemple dans le code |
|---|---|
| Héritage, classes abstraites | `Character` → `Humanoid` / `Creature` → 8 espèces ; `Building` → 11 bâtiments |
| Interfaces | `Workable`, `Entertainable`, `FantasticBeing`, `IMaintenable`, `ITurnListener`, `ISimulationEvent` |
| Types scellés | `Character` est `sealed permits Humanoid, Creature`. `CharacterReport.kindOf` fait un `switch` exhaustif sans `default` |
| Généricité | `TurnHistory<T>`, `Sorting.mergeSort(List<T>, Comparator<? super T>)`, `SantaVillage.getBuildingsOfType(Class<T>)` |
| Records | `ActionResult`, `BuildingReport`, `CharacterReport`, `PackReport`, `GameRules`, `GameSummary`, `VillageStatus`, `SimulationEvent` |
| Collections | `ArrayList`, `HashSet` (membres d'une meute), `EnumMap` (index rang × sexe, compteurs du journal), `LinkedHashMap`, `ArrayDeque` (historique), `CopyOnWriteArrayList` (abonnés) |
| Itérateurs | `TurnHistory` renvoie son propre `Iterator` en lecture seule, `descendingIterator()` pour lire la valeur d'avant |
| Exceptions | `VillageRuleException`, exception vérifiée levée par `placeBuilding` / `placeCharacter` et attrapée par `addBuilding` / `welcomeCharacter`. Les `IOException` de l'export du journal sont remontées à l'IHM |
| Threads | `JournalExportTask` (`javafx.concurrent.Task`) écrit le journal sur disque dans un thread daemon, hors du thread JavaFX |
| Tri | `Sorting.mergeSort` : tri fusion stable en O(n log n), utilisé pour la hiérarchie d'une meute et le classement des meutes |

## 5. Structures de données et complexité

- **Tour de jeu en O(P + B)**, avec P personnages et B bâtiments : chacun n'est parcouru qu'un nombre
  constant de fois.
- **Meute** : l'index `EnumMap<DominationRank, EnumMap<Gender, Integer>>` répond en O(1) à
  « combien de mâles β ? ». La force totale est tenue à jour à chaque entrée ou sortie.
- **Hiérarchie** : le tri fusion est stable. Deux loups de même niveau gardent leur ordre d'arrivée,
  donc le classement ne change pas d'un tour à l'autre sans raison.
- **Hurlements** : le médiateur parcourt les membres une seule fois, en O(N), sans boucle
  hurlement → réponse → hurlement.

## 6. Stratégie de test

- JUnit 5, un fichier de test par classe importante. Le hasard est injecté (`Random` passé au moteur),
  et un `FixedRandom` force tous les événements (0.0) ou aucun (0.99).
- JaCoCo mesure la couverture du modèle (`mvn verify`). Le build échoue sous 85 % de lignes couvertes.
- GitHub Actions lance `mvn verify` et la Javadoc à chaque push et à chaque PR.
- L'IHM se teste à la main en suivant les scénarios du [manuel d'utilisation](manuel-utilisation.md).
