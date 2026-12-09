# Manuel d'utilisation – Village du Père Noël

## Installation

Prérequis : un JDK 25 et Maven 3.8 ou plus. JavaFX est récupéré automatiquement par Maven.

```bash
git clone https://github.com/MORSILLI-Timeo-25002755/P_Noel.git
cd P_Noel
mvn javafx:run
```

Sous **Eclipse** : *File > Import > Existing Maven Projects*, puis choisir le dossier `P_Noel`.
Les fichiers `.project` et `.classpath` sont fournis. Pour lancer le jeu : clic droit sur le projet,
*Run As > Maven build…*, objectif `javafx:run`.

Sous **IntelliJ** : ouvrir le dossier, puis lancer l'objectif Maven `javafx:run`.

## L'écran

- **En-tête** : l'heure du village et le numéro du tour, la magie de Noël totale (avec son évolution
  depuis le tour précédent, par exemple « (+35) »), la barre de progression entre la défaite (2000)
  et la tournée (3850), le nombre de personnages et la superficie occupée, et les actions restantes
  du Père Noël. Le badge violet « Saison des amours » s'affiche tous les 3 jours.
- **Village** : une carte par bâtiment (ouvert ou fermé, propreté, occupants). Un clic ouvre le
  panneau d'inspection à droite.
- **Personnages** : le tableau de tous les habitants, avec leur faim, leur fatigue, leur magie et
  le bâtiment où ils se trouvent.
- **Colonie** : les meutes de lycanthropes classées par force, le couple α, la hiérarchie et les solitaires.
- **Journal** : tous les événements, filtrables par type et exportables.

## Scénario 1 – Jouer une partie jusqu'à la tournée

1. Lancer l'application et cliquer sur **Nouvelle partie** dans la fenêtre d'accueil.
2. Noter la magie de départ (environ 2980) dans l'en-tête.
3. Cliquer sur **Intervalle suivant** : le village vit 4 heures. Le journal affiche « Tour 1 »
   et la magie change, par exemple « (+12) ».
4. À chaque tour, utiliser les 4 actions du Père Noël pour garder les bâtiments propres et placer
   les personnages fatigués au repos (scénarios 2 et 3).
5. Quand la magie atteint 3850, la fenêtre **Fin de partie** annonce la tournée avec le bilan :
   tours joués, magie, personnages restants et rencontres funèbres.
6. Cliquer sur **Nouvelle partie** pour recommencer, ou sur **Fermer** pour garder le village affiché.

Astuce : le bouton **Lecture auto** enchaîne les tours tout seul. Un nouveau clic le met en pause.

## Scénario 2 – Entretenir un bâtiment sale

1. Dans l'onglet **Village**, repérer une carte avec le badge orange « Correct » ou rouge « Mauvais ».
2. Cliquer sur la carte : le panneau d'inspection affiche le détail du bâtiment.
3. Cliquer sur **Entretenir ce bâtiment (1 action)**. Le message en vert confirme l'entretien,
   la propreté repasse à « Bon » et le compteur d'actions baisse de 1.
4. Si le bouton est grisé, une infobulle donne la raison : plus d'action ce tour, bâtiment déjà
   propre, ou bâtiment sans entretien comme les réserves.

Un bâtiment en mauvais état ne fait plus rien et fait perdre de la magie à ses occupants.
Le confiseur, par exemple, ne nourrit plus personne.

## Scénario 3 – Transférer un personnage

1. Cliquer sur un bâtiment occupé, par exemple **Atelier de jouets**.
2. Dans le tableau des occupants, sélectionner un lutin très fatigué.
3. Cliquer sur **Transférer… (1 action)**. La boîte de dialogue liste tous les bâtiments :
   ceux qui peuvent l'accueillir sont marqués ✔, les autres sont grisés avec la raison du refus
   (chalet dortoir de l'autre genre, enclos plein, etc.).
4. Choisir **Chalet des lutins** et valider. Au tour suivant, le lutin se repose et sa fatigue baisse.

Les lycanthropes qui vivent en meute ne peuvent pas être transférés seuls. Seuls les solitaires
peuvent l'être.

## Scénario 4 – Suivre la colonie de lycanthropes

1. Ouvrir l'onglet **Colonie**. En haut s'affichent le nombre de meutes et de solitaires.
2. Cliquer sur une meute à gauche. À droite apparaissent le mâle α et la femelle α (âge, force,
   niveau), puis tous les membres rangés de α à ω.
3. Jouer plusieurs tours avec **Lecture auto** pendant la **saison des amours** (badge violet) :
   des louveteaux apparaissent dans la meute. Hors saison, des dominations font bouger les rangs.
4. Le tableau **Solitaires** liste les loups sans meute. Deux solitaires de sexe opposé dans un
   même enclos fondent une nouvelle meute au tour suivant.

## Scénario 5 – Retrouver et exporter les événements

1. Ouvrir l'onglet **Journal**.
2. Dans **Afficher**, choisir « Rencontre funèbre » pour ne garder que ces événements, ou
   « Tous les événements » pour tout revoir.
3. Cliquer sur **Exporter le journal**, puis choisir un fichier `.txt`.
4. L'export tourne en tâche de fond : la fenêtre reste utilisable et le bouton se réactive à la fin.
   Le fichier commence par un bilan par type d'événement, suivi de tout le journal horodaté.
5. Si l'écriture échoue (dossier protégé, disque plein), un message d'erreur en donne la raison.

## Scénario 6 – Perdre une partie

1. Nouvelle partie, puis **Lecture auto** sans jamais utiliser les actions du Père Noël.
2. Les bâtiments se salissent, les personnages affamés perdent de la magie et des lutins farceurs
   font des bêtises (le journal les signale en orange).
3. Si la magie descend sous 2000, la barre devient rouge et la fenêtre **Fin de partie** annonce
   la défaite. Sans aucune action, on gagne quand même environ une partie sur quatre : la
   simulation garde une part de hasard.

## Lancer les tests

```bash
mvn test        # 160+ tests JUnit 5, sans ouvrir de fenêtre
mvn verify      # tests + rapport de couverture JaCoCo (target/site/jacoco/index.html)
mvn javadoc:javadoc   # documentation dans target/reports/apidocs/index.html
```
