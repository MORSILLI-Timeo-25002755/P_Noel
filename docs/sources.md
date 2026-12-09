# Sources utilisées

## Sujets et cours

- Sujet TD3 « Java, cas pratique » : [`docs/sujet/questions.pdf`](sujet/questions.pdf)
- Sujet TD4 « Algorithmique avancée » (colonie de lycanthropes) : [`docs/sujet/lycanthropes.pdf`](sujet/lycanthropes.pdf)
- Cours *Qualité de développement*, M. Martin Nevot : https://www.mickael-martin-nevot.com/univ-amu/iut/but-informatique/qualite-de-developpement/
- Vade-mecum communication écrite et orale, M. Martin Nevot : https://www.mickael-martin-nevot.com/recueil-des-cours/

## Documentation technique

- Java SE 25, API et spécification du langage (types scellés, records, pattern matching dans `switch`) : https://docs.oracle.com/en/java/javase/25/
- JEP 409, *Sealed Classes* : https://openjdk.org/jeps/409
- OpenJFX 27 (`Timeline`, `Task`, `TableView`, FXML) : https://openjfx.io/
- JUnit 5, guide utilisateur : https://junit.org/junit5/docs/current/user-guide/
- JaCoCo, plugin Maven : https://www.jacoco.org/jacoco/trunk/doc/maven.html
- GitHub Actions, `actions/setup-java` : https://github.com/actions/setup-java
- Maven, plugins Javadoc et Surefire : https://maven.apache.org/plugins/

## Algorithmique et conception

- Tri fusion, principe et stabilité : T. H. Cormen et al., *Introduction to Algorithms*, chapitre 2.3
- Patrons de conception (Observer, Singleton, Template Method, Factory, Mediator, State) :
  E. Gamma et al., *Design Patterns*, Addison-Wesley

## Utilisation de l'IA

On a utilisé l'IA générative comme outil d'aide, à trois endroits :

- **Code répétitif** : on lui a fait écrire les parties génériques et sans difficulté (constructeurs,
  accesseurs, sous-classes de bâtiments et de personnages qui se ressemblent, squelettes de tests).
  Ça nous a fait gagner du temps pour nous concentrer sur la logique de la simulation.
- **Issues GitHub** : on s'en est servi pour rédiger les issues à partir du sujet (titre, description,
  critères de validation), ce qui nous a permis de découper le travail et de nous le répartir plus vite.
- **Points techniques** : quand on ne savait pas comment implémenter quelque chose, on lui a demandé
  de nous l'expliquer. Par exemple, l'export du journal bloquait la fenêtre parce que l'écriture du
  fichier se faisait sur le thread JavaFX. L'IA nous a expliqué le principe des `Task` JavaFX : faire
  le travail long dans un thread de fond, puis revenir sur le thread JavaFX pour mettre à jour
  l'interface (`setOnSucceeded`, `Platform.runLater`). C'est ce qu'on a fait dans `JournalExportTask`.

Dans tous les cas, on a relu, testé et adapté le code proposé avant de l'intégrer. La conception
(hiérarchie des classes, patrons utilisés, règles du village) vient de nous.

## Historique des prompts (SAAD / « IA »)

Le sujet demande l'historique intégral des prompts de toute utilisation d'un système algorithmique
d'aide à la décision, à partir du modèle Notion fourni :
https://app.notion.com/p/Historique-des-prompts-3c7d3b60e70180578c11c65b8055c128

**À compléter par l'équipe avant le rendu** : lien vers notre page d'historique et outils utilisés.

- Lien vers l'historique : _à renseigner_
- Outils utilisés : _à renseigner_
