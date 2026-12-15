# EcoCollecte : lancer le projet (guide pour l'enseignant)

Projet intégré COO–POO, 2BI, IHEC Carthage.
Java 25 + JavaFX 27.0.1 + Maven. Interface en code Java pur (sans FXML).

## 1. Prérequis

- _JDK 25_ (Eclipse Temurin ou Oracle OpenJDK)
- _Maven_ (inclus dans IntelliJ IDEA, sinon à installer séparément)
- Une connexion Internet au premier lancement (Maven télécharge JavaFX tout seul)
- IntelliJ IDEA (recommandé) / VS Code

Aucun chemin JavaFX ni option VM à configurer : Maven télécharge la bonne version pour Windows ou Linux.

## 2. Structure du projet

Les sources se trouvent directement dans `src/` (et non dans `src/main/java`).
Le fichier `pom.xml` le déclare de la manière suivante :

```xml
<build>
    <sourceDirectory>src</sourceDirectory>
</build>
```

```text
EcoCollecte/
├── pom.xml
├── README.md
└── src/
    ├── model/
    │   ├── Utilisateur.java
    │   ├── Citoyen.java
    │   ├── AgentCollecte.java
    │   ├── Administrateur.java
    │   ├── Conteneur.java
    │   ├── Plastique.java
    │   ├── Verre.java
    │   ├── Organique.java
    │   ├── Signalement.java
    │   ├── Tournee.java
    │   ├── Collecte.java
    │   └── StatutTournee.java
    ├── service/
    │   ├── IGestionAuthentification.java
    │   ├── IGestionConteneur.java
    │   ├── IGestionSignalement.java
    │   ├── IGestionStatistiques.java
    │   └── IGestionTournee.java
    ├── controller/
    │   ├── GestionnaireAuthentification.java
    │   ├── GestionnaireConteneur.java
    │   ├── GestionnaireSignalement.java
    │   ├── GestionnaireStatistiques.java
    │   ├── GestionnaireTournee.java
    │   ├── ServiceNotification.java
    │   └── DonneesTest.java
    └── view/
        ├── Lanceur.java
        ├── EcoCollecteApp.java
        ├── EcranConnexion.java
        ├── EcranCitoyen.java
        ├── EcranAgent.java
        ├── EcranAdministrateur.java
        ├── Apparence.java
        ├── PanneauStatistiques.java
        ├── CelluleConteneur.java
        ├── CelluleCollecte.java
        ├── FabriqueCelluleConteneur.java
        ├── FabriqueCelluleCollecte.java
        └── MainConsole.java
```

## 3. Lancer l'application (méthode la plus fiable)

### Option A : avec Maven en terminal

Ouvrir un terminal dans le dossier contenant pom.xml, puis :

mvn clean compile javafx:run

### Option B : avec IntelliJ IDEA

1. File > Open : choisir le dossier qui contient directement pom.xml
   (cliquer sur « Trust project » puis « Load Maven project »).
2. File > Project Structure > Project : _SDK = 25_ et _Language level = 25_.
3. File > Settings > Editor > File Encodings : mettre _UTF-8_ partout.
4. Dans la fenêtre _Maven_ (à droite) :
   - cliquer sur _Reload All Maven Projects_ ;
   - Lifecycle > clean, puis Lifecycle > compile (attendre BUILD SUCCESS) ;
   - Plugins > javafx > javafx:run (double-clic).

La flèche verte de `Lanceur.java` peut échouer avec
`Could not find or load main class view.Lanceur`, car les sources sont dans `src/` et non
dans `src/main/java`. Dans ce cas, utiliser `javafx:run` ci-dessus.
Il faut toujours lancer `Lanceur` et jamais `EcoCollecteApp` directement.

## 4. Identifiants de test

| Rôle              | Email                  | Mot de passe |
| ----------------- | ---------------------- | ------------ |
| Citoyen           | amina@ecocollecte.tn   | citoyen123   |
| Citoyen           | youssef@ecocollecte.tn | citoyen123   |
| Agent de collecte | sami@ecocollecte.tn    | agent123     |
| Agent de collecte | hela@ecocollecte.tn    | agent123     |
| Administrateur    | admin@ecocollecte.tn   | admin123     |

Les données sont en mémoire et rechargées à chaque démarrage.

## 5. Test console (sans interface)

Exécuter MainConsole (flèche verte dans IntelliJ), puis choisir 1 :
50 tests automatiques des règles de gestion, tous doivent afficher [OK].
Le choix 2 ouvre un menu interactif par rôle.

## 6. Problèmes fréquents

| Message                                        | Cause                                                                              | Solution                                                                                          |
| ---------------------------------------------- | ---------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| package javafx... does not exist               | Maven n'a pas téléchargé JavaFX, ou le projet n'est pas reconnu comme projet Maven | Clic droit sur pom.xml > _Add as Maven Project_, puis _Reload All Maven Projects_ (avec Internet) |
| cannot find symbol ... Apparence ou Conteneur  | Fichier manquant ou imports absents                                                | Vérifier que tous les fichiers de src/view sont présents (voir arborescence)                      |
| illegal start of type                          | Commentaire ou caractère parasite après un copier-coller                           | Corriger la ligne indiquée                                                                        |
| Could not find or load main class view.Lanceur | Les classes ne sont pas compilées dans target/classes                              | Lancer mvn clean compile javafx:run ou Lifecycle > compile puis javafx:run                        |
| class file has wrong version 69.0              | JDK antérieur à 25                                                                 | SDK du projet = 25, et JDK de Maven (Settings > Maven > Runner et Importing) = 25                 |
| Accents illisibles (Ã©)                        | Encodage non UTF-8                                                                 | UTF-8 partout ; dans le terminal Windows : chcp 65001                                             |
| Unsupported JavaFX configuration               | Avertissement JavaFX                                                               | Sans conséquence, à ignorer                                                                       |
