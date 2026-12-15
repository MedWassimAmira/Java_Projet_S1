# EcoCollecte : lancer le projet (guide pour l'enseignant)

Projet intégré COO–POO, 2BI, IHEC Carthage.
Java 25 + JavaFX 27.0.1 + Maven. Interface en code Java pur (sans FXML).

## 1. Présentation et objectif

**EcoCollecte** est une application JavaFX de gestion intelligente des conteneurs de déchets. Elle met en relation trois types d’utilisateurs : les citoyens, les agents de collecte et les administrateurs.

L’application permet de :

- aider les citoyens à identifier le conteneur approprié selon le type de déchet ;
- signaler un conteneur plein ou presque plein ;
- calculer une priorité de collecte pour chaque conteneur ;
- générer des tournées de collecte ordonnées selon l’urgence ;
- suivre les volumes collectés grâce à des statistiques ;
- permettre à l’administrateur de gérer les conteneurs.

L’interface graphique est entièrement écrite en Java, sans fichier FXML. Le projet suit une organisation inspirée de MVC :

- `model` : classes métier (`Conteneur`, `Citoyen`, `Tournee`, etc.) ;
- `service` : contrats des fonctionnalités sous forme d’interfaces ;
- `controller` : implémentation des règles de gestion ;
- `view` : écrans JavaFX.

## 2. Fonctionnement général

Le fonctionnement de l’application suit le cycle suivant :

1. L’utilisateur se connecte avec un email et un mot de passe.
2. Selon son rôle, l’application affiche l’espace citoyen, agent ou administrateur.
3. Le citoyen consulte les conteneurs et peut signaler celui qu’il considère comme plein.
4. Un signalement actif augmente la priorité du conteneur.
5. L’agent de collecte peut actualiser le taux de remplissage constaté.
6. L’agent choisit un quartier et génère une tournée.
7. La tournée contient uniquement les conteneurs nécessitant une collecte, triés par priorité décroissante.
8. L’agent valide la collecte conteneur par conteneur, puis clôture la tournée.
9. Après une collecte validée, le taux du conteneur est réinitialisé, la date de collecte est mise à jour et ses signalements deviennent inactifs.
10. Les statistiques sont recalculées à partir des collectes validées.

Les données sont conservées en mémoire pendant l’exécution. Elles sont donc réinitialisées à chaque redémarrage de l’application.

## 3. Fonctionnalités selon le rôle

### Citoyen

L’espace citoyen contient trois onglets :

- **Conteneurs et signalement** : consultation de la liste des conteneurs avec leur quartier, leur type, leur capacité, leur taux de remplissage, le nombre de signalements actifs et leur priorité. Des filtres par quartier et par type sont disponibles. Le citoyen peut sélectionner un conteneur et le signaler comme plein, avec un commentaire facultatif.
- **Fiche de tri** : affichage des déchets acceptés et refusés pour les conteneurs Plastique, Verre et Organique.
- **Mes signalements** : historique des signalements effectués par le citoyen, avec leur état actif ou inactif. Un signalement redevient inactif après la collecte du conteneur.

### Agent de collecte

L’espace agent contient quatre onglets :

- **Ma tournée** : choix d’un quartier, génération de la tournée, consultation de l’ordre de passage, validation de la collecte d’un conteneur et clôture de la tournée.
- **Conteneurs et taux** : consultation et filtrage des conteneurs, puis mise à jour du taux de remplissage constaté sur le terrain.
- **Statistiques** : volumes collectés par type de déchet, nombre de collectes validées et volume total.
- **Notifications** : liste des conteneurs urgents, c’est-à-dire ceux dont la priorité est supérieure ou égale au seuil d’urgence.

Une collecte ne peut être validée que si elle appartient à une tournée en cours.

### Administrateur

L’espace administrateur permet de :

- consulter la liste des conteneurs ;
- filtrer les conteneurs par quartier et par type ;
- ajouter un conteneur ;
- modifier l’adresse, le quartier, la capacité ou le taux d’un conteneur ;
- supprimer un conteneur si aucune tournée en cours ne l’utilise ;
- consulter les statistiques de collecte.

## 4. Calcul de la priorité d’un conteneur

Chaque conteneur possède une priorité calculée dynamiquement. Cette priorité dépend de son taux de remplissage, du nombre de signalements actifs et, pour les déchets organiques, du nombre de jours depuis la dernière collecte.

| Type de conteneur | Formule de priorité             | Explication                                                                                           |
| ----------------- | ------------------------------- | ----------------------------------------------------------------------------------------------------- |
| Plastique         | `P = T + 5 × S`                 | Le taux de remplissage est majoré de 5 points par signalement actif.                                  |
| Verre             | `P = 1,5 × T + 5 × S`           | Le verre est pondéré davantage car son poids et son encombrement rendent la collecte plus importante. |
| Organique         | `P = T × (1 + 0,1 × J) + 5 × S` | La priorité augmente avec le nombre de jours depuis la dernière collecte.                             |

Avec :

- `P` : priorité du conteneur ;
- `T` : taux de remplissage ;
- `S` : nombre de signalements actifs ;
- `J` : nombre de jours depuis la dernière collecte.

La priorité est plafonnée à `100`. Les seuils utilisés sont les suivants :

| Priorité         | Signification                                               |
| ---------------- | ----------------------------------------------------------- |
| `P ≥ 80`         | Conteneur urgent, affiché dans les notifications de l’agent |
| `50 ≤ P &lt; 80` | Conteneur à collecter, pouvant entrer dans une tournée      |
| `P &lt; 50`      | Conteneur non prioritaire                                   |

Ces règles permettent d’ordonner les tournées en traitant d’abord les conteneurs les plus critiques.

## 5. Aperçu des écrans

L’application se présente sous la forme d’une fenêtre unique avec un bandeau supérieur contenant :

- le nom **EcoCollecte** ;
- le titre de l’espace actuel ;
- le nom et le rôle de l’utilisateur connecté ;
- un bouton de déconnexion.

Les principaux écrans sont :

- l’écran de connexion ;
- l’espace citoyen, avec les conteneurs, la fiche de tri et les signalements ;
- l’espace agent, avec les tournées, les conteneurs, les statistiques et les notifications ;
- l’espace administrateur, avec la gestion des conteneurs et les statistiques.

## 6. Prérequis

- _JDK 25_ (Eclipse Temurin ou Oracle OpenJDK)
- _Maven_ (inclus dans IntelliJ IDEA, sinon à installer séparément)
- Une connexion Internet au premier lancement (Maven télécharge JavaFX tout seul)
- IntelliJ IDEA (recommandé) / VS Code

Aucun chemin JavaFX ni option VM à configurer : Maven télécharge la bonne version pour Windows ou Linux.

## 7. Structure du projet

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

## 8. Lancer l'application (méthode la plus fiable)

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

## 9. Identifiants de test

| Rôle              | Email                  | Mot de passe |
| ----------------- | ---------------------- | ------------ |
| Citoyen           | amina@ecocollecte.tn   | citoyen123   |
| Citoyen           | youssef@ecocollecte.tn | citoyen123   |
| Agent de collecte | sami@ecocollecte.tn    | agent123     |
| Agent de collecte | hela@ecocollecte.tn    | agent123     |
| Administrateur    | admin@ecocollecte.tn   | admin123     |

Les données sont en mémoire et rechargées à chaque démarrage.

## 10. Test console (sans interface)

Exécuter MainConsole (flèche verte dans IntelliJ), puis choisir 1 :
50 tests automatiques des règles de gestion, tous doivent afficher [OK].
Le choix 2 ouvre un menu interactif par rôle.

## 11. Problèmes fréquents

| Message                                        | Cause                                                                              | Solution                                                                                          |
| ---------------------------------------------- | ---------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| package javafx... does not exist               | Maven n'a pas téléchargé JavaFX, ou le projet n'est pas reconnu comme projet Maven | Clic droit sur pom.xml > _Add as Maven Project_, puis _Reload All Maven Projects_ (avec Internet) |
| cannot find symbol ... Apparence ou Conteneur  | Fichier manquant ou imports absents                                                | Vérifier que tous les fichiers de src/view sont présents (voir arborescence)                      |
| illegal start of type                          | Commentaire ou caractère parasite après un copier-coller                           | Corriger la ligne indiquée                                                                        |
| Could not find or load main class view.Lanceur | Les classes ne sont pas compilées dans target/classes                              | Lancer mvn clean compile javafx:run ou Lifecycle > compile puis javafx:run                        |
| class file has wrong version 69.0              | JDK antérieur à 25                                                                 | SDK du projet = 25, et JDK de Maven (Settings > Maven > Runner et Importing) = 25                 |
| Accents illisibles (Ã©)                        | Encodage non UTF-8                                                                 | UTF-8 partout ; dans le terminal Windows : chcp 65001                                             |
| Unsupported JavaFX configuration               | Avertissement JavaFX                                                               | Sans conséquence, à ignorer                                                                       |
