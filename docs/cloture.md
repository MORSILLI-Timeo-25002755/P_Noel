# Clôture du projet – Village du Père Noël

## 1. Synthèse

Les deux sujets (TD3 Village du Père Noël, TD4 Colonie de lycanthropes) sont réunis dans un seul
jeu JavaFX. Le joueur incarne le Père Noël et doit amener la magie de Noël jusqu'au seuil de la
tournée avant qu'elle ne s'éteigne. Toutes les règles du sujet sont dans le modèle, en Java pur
et testé. L'interface ne fait qu'afficher et déclencher les tours.

| Indicateur | Valeur |
|---|---|
| Durée | du 19 novembre au 10 décembre 2026 |
| Organisation | 7 jalons, 32 issues GitHub, une PR par issue, merge en rebase uniquement |
| Code | 12 paquetages, environ 90 classes |
| Tests | plus de 160 tests JUnit 5, tous verts, sans fenêtre |
| Couverture (JaCoCo, modèle) | environ 93 % des lignes, 81 % des branches, seuil bloquant à 85 % |
| Intégration continue | GitHub Actions : `mvn verify` + Javadoc à chaque push et PR |

### Répartition

| Membre | Jalons | Contenu |
|---|---|---|
| Timeo Morsilli | M1, M2 | Socle Maven/JavaFX/MVC, nourriture, personnages (humanoïdes, créatures, lutins farceurs, rencontres funèbres) |
| Matteo Yanni | M3, M4, M5, ajustements finaux | Bâtiments et activités automatiques, Père Noël, village, moteur par tours, victoire et défaite, qualité, tests, documentation |
| Lohann Balbas | M6, M7 | Lycanthropes (rangs, meute, couple α, domination, solitaires, hurlements, transformation, colonie) et interface JavaFX |

## 2. Bilan technique

- **Architecture** : le MVC est respecté et contrôlé par `ArchitectureTest`. Le modèle ne connaît
  pas JavaFX, ce qui nous a permis de tester la simulation entière en JUnit.
- **Moteur** : un tour est une passe synchrone en O(P + B). La `Timeline` JavaFX se contente de
  l'appeler. Le hasard est injecté, donc chaque test est reproductible.
- **Colonie** : un index rang × sexe dans une `EnumMap` donne des réponses en O(1). Le
  `HowlMediator` évite que chaque loup garde une référence vers tous les autres.
- **Équilibrage** : nous avons simulé 300 parties sans fenêtre. Sans aucune action, on gagne environ
  une partie sur quatre. Un joueur qui gère la faim et le repos en gagne environ 60 % en une
  quinzaine de tours.
- **Ajustements finaux** :
  - `Character` scellé ;
  - historique générique et itérable des tours ;
  - tri fusion maison ;
  - exception métier `VillageRuleException` ;
  - export du journal dans un thread JavaFX ;
  - onglet Colonie ;
  - JaCoCo et CI ;
  - Javadoc complète.

## 3. Problèmes rencontrés

| Problème | Cause | Solution |
|---|---|---|
| PR des activités automatiques (#14) impossible à merger | Branche partie de l'ancienne API `ICharacter`, avec un commit de merge | Branche réécrite sur la nouvelle API en commits linéaires, puis merge en rebase |
| Tests qui s'influencent entre eux | Les singletons (`SantaClaus`, `ClockTower`, `SantaHouse`) gardaient l'état du test précédent | `resetInstance()` appelé dans chaque `@BeforeEach`, centralisé dans `VillageInitializer.resetSingletons()` |
| `IllegalStateException` à la fin de partie en lecture auto | `showAndWait()` est interdit pendant une animation `Timeline` | Le dialogue est décalé avec `Platform.runLater` |
| Partie gagnée ou perdue en 3 tours | Seuils posés au hasard | Calibrage sur 300 parties simulées (seuils 2000 / 3850) |
| Message « affamé » répété à chaque tour | L'alerte était émise tant que la faim restait au maximum | L'alerte n'est émise qu'au passage dans l'état affamé |
| Plantage de l'onglet Colonie | Un solitaire n'a pas de rang (`null`) | Rang affiché « - » pour les solitaires, repéré en lançant l'application |

## 4. Écarts avec les prévisions

- **Planning** : l'interface (M7) était prévue en parallèle des lycanthropes. Elle est arrivée
  après, car elle dépendait de la colonie. L'onglet Colonie (#31) n'a été terminé que dans la
  PR d'ajustements finaux.
- **Qualité** : JaCoCo, la CI et la Javadoc complète étaient prévus « au fil de l'eau ». Ils ont
  été mis en place en fin de projet, après un audit de notre travail face au barème.
- **Fonctionnalités en plus** :
  - lecture automatique ;
  - filtre et export du journal ;
  - tendance de la magie ;
  - raisons de refus affichées sur les boutons ;
  - bilan de fin de partie.
- **Abandonné** : la sauvegarde d'une partie, faute de temps. L'export du journal couvre en
  partie le besoin de garder une trace.

## 5. Mesures d'amélioration

- Mettre la CI et JaCoCo **dès le premier jalon**, pour que la couverture soit suivie à chaque PR
  plutôt que vérifiée à la fin.
- Tester aussi les contrôleurs JavaFX (TestFX en mode headless avec Monocle). Aujourd'hui, la
  couverture mesurée ne porte que sur le modèle.
- Écrire la Javadoc en même temps que le code. La rattraper à la fin coûte plus cher.
- Découper les jalons pour que deux membres ne dépendent pas l'un de l'autre en fin de projet.
  L'IHM attendait la colonie.
- Pistes pour le jeu :
  - sauvegarde et chargement d'une partie (sérialisation du village) ;
  - niveaux de difficulté (`GameRules`) ;
  - graphique de la magie sur les 20 derniers tours, à partir de `TurnHistory`.
