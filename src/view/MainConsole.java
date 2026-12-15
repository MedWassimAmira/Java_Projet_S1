package view;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

import controller.DonneesTest;
import controller.GestionnaireAuthentification;
import controller.GestionnaireConteneur;
import controller.GestionnaireSignalement;
import controller.GestionnaireStatistiques;
import controller.GestionnaireTournee;
import controller.ServiceNotification;
import model.AgentCollecte;
import model.Citoyen;
import model.Collecte;
import model.Conteneur;
import model.Signalement;
import model.Tournee;
import model.Utilisateur;
import service.IGestionAuthentification;
import service.IGestionConteneur;
import service.IGestionSignalement;
import service.IGestionStatistiques;
import service.IGestionTournee;

/**
 * Vue CONSOLE (classe de test) : vérifie la logique métier sans l'interface JavaFX.
 *   1. Tests automatiques : un test par règle de gestion, affiché [OK] ou [ÉCHEC].
 *   2. Menu interactif : connexion puis menu selon le rôle (comme le Main du TD 3).
 * Vu en cours : vue console avec un menu (chapitre « La collection d'objets », TD 3 Q8).
 */
public class MainConsole {

    // Vu en cours : Scanner pour lire le clavier (chapitre 1)
    private static Scanner sc = new Scanner(System.in);

    // Les gestionnaires sont manipulés à travers leurs INTERFACES (package service)
    private static IGestionAuthentification gestionAuth;
    private static IGestionConteneur gestionConteneur;
    private static IGestionSignalement gestionSignalement;
    private static IGestionTournee gestionTournee;
    private static IGestionStatistiques gestionStatistiques;
    private static ServiceNotification serviceNotification;

    // Compteurs des tests automatiques
    private static int nbOk = 0;
    private static int nbEchecs = 0;
    private static boolean donneesChargees = false;

    public static void main(String[] args) {
        int choix;
        // Vu en cours : do-while + switch (chapitre 1, TD 3 Q8)
        do {
            System.out.println();
            System.out.println("===== EcoCollecte (console) =====");
            System.out.println("1. Lancer les tests automatiques des règles de gestion");
            System.out.println("2. Se connecter (menu interactif, données de test)");
            System.out.println("0. Quitter");
            choix = lireEntier("Votre choix : ");
            switch (choix) {
                case 1:
                    lancerTests();
                    break;
                case 2:
                    // Les données de test ne sont chargées qu'une fois (sinon les compteurs
                    // static continueraient et les numéros changeraient à chaque connexion)
                    if (!donneesChargees) {
                        initialiser(true);
                        donneesChargees = true;
                    }
                    menuConnexion();
                    break;
                case 0:
                    System.out.println("Au revoir.");
                    break;
                default:
                    System.out.println("Choix invalide.");
                    break;
            }
        } while (choix != 0);
    }

    /** Crée les gestionnaires et les relie entre eux (et charge les données de test si demandé). */
    private static void initialiser(boolean avecDonnees) {
        GestionnaireConteneur gc = new GestionnaireConteneur();
        GestionnaireTournee gt = new GestionnaireTournee(gc);
        gc.setGestionTournee(gt);   // RG10
        serviceNotification = new ServiceNotification();
        gestionConteneur = gc;
        gestionTournee = gt;
        gestionAuth = new GestionnaireAuthentification();
        gestionSignalement = new GestionnaireSignalement(gc, serviceNotification);
        gestionStatistiques = new GestionnaireStatistiques(gt);
        if (avecDonnees) {
            DonneesTest.charger(gestionAuth, gestionConteneur, gestionSignalement, gestionTournee);
        }
    }

    // =====================================================================
    // Lecture clavier
    // =====================================================================

    /**
     * Lit un entier. Piège vu en cours : après nextInt(), le retour à la ligne reste dans le
     * tampon et le nextLine() suivant renvoie une chaîne vide. Pour l'éviter, on lit TOUJOURS
     * une ligne entière avec nextLine(), puis on la convertit. Si la saisie n'est pas un nombre,
     * on redemande (contrôle de saisie).
     */
    private static int lireEntier(String question) {
        double valeur = -1;
        boolean valide = false;
        while (!valide) {
            System.out.print(question);
            String ligne = sc.nextLine();
            valeur = convertir(ligne);
            // Un entier est un nombre sans partie décimale
            if (valeur != -1 && valeur == (int) valeur) {
                valide = true;
            } else if (ligne.trim().equals("-1")) {
                valide = true;
            } else {
                System.out.println("Veuillez saisir un nombre entier.");
            }
        }
        return (int) valeur;
    }

    /** Lit un nombre réel (retourne -1 si la saisie est invalide). */
    private static double lireReel(String question) {
        System.out.print(question);
        return convertir(sc.nextLine());
    }

    private static String lireTexte(String question) {
        System.out.print(question);
        return sc.nextLine();
    }

    /** Conversion texte vers nombre (même règle que GestionnaireConteneur.lireNombre). */
    private static double convertir(String texte) {
        if (gestionConteneur == null) {
            initialiser(false);
        }
        return gestionConteneur.lireNombre(texte);
    }

    // =====================================================================
    // Menu interactif
    // =====================================================================
    private static void menuConnexion() {
        System.out.println();
        System.out.println("Identifiants de test : amina@ecocollecte.tn / citoyen123, "
                + "sami@ecocollecte.tn / agent123, admin@ecocollecte.tn / admin123");
        String email = lireTexte("Email : ");
        String mdp = lireTexte("Mot de passe : ");
        Utilisateur u = gestionAuth.authentifier(email, mdp);
        System.out.println(gestionAuth.getMessage());
        if (u == null) {
            return;
        }
        // Le rôle est donné par getRole() (polymorphisme). Ici le CAST est pertinent
        // (questions de réflexion n° 16) : les menus ont besoin d'un objet Citoyen ou
        // AgentCollecte. Le test sur getRole() joue le rôle de instanceof : le cast est sûr.
        if (u.getRole().equals(Utilisateur.ROLE_CITOYEN)) {
            menuCitoyen((Citoyen) u);
        } else if (u.getRole().equals(Utilisateur.ROLE_AGENT)) {
            menuAgent((AgentCollecte) u);
        } else {
            menuAdministrateur();
        }
        gestionAuth.deconnecter(u);
        System.out.println(gestionAuth.getMessage());
    }

    private static void afficherListe(ArrayList<Conteneur> liste) {
        if (liste.size() == 0) {
            System.out.println("(aucun conteneur)");
        }
        for (Conteneur c : liste) {
            // Vu en cours : println(objet) appelle toString() (questions de réflexion n° 12)
            System.out.println(c);
        }
    }

    private static void consulterAvecFiltre() {
        System.out.println("Quartiers : " + gestionConteneur.getQuartiers());
        String q = lireTexte("Quartier (vide = tous) : ");
        String t = lireTexte("Type Plastique / Verre / Organique (vide = tous) : ");
        afficherListe(gestionConteneur.consulterConteneurs(q, t));
    }

    private static void afficherStatistiques() {
        for (String ligne : gestionStatistiques.genererStatistiques()) {
            System.out.println(ligne);
        }
    }

    private static void menuCitoyen(Citoyen citoyen) {
        int choix;
        do {
            System.out.println();
            System.out.println("--- Menu Citoyen (" + citoyen.getNom() + ") ---");
            System.out.println("1. Consulter les conteneurs (filtre quartier / type)");
            System.out.println("2. Signaler un conteneur plein");
            System.out.println("3. Fiche de tri");
            System.out.println("4. Mes signalements");
            System.out.println("0. Se déconnecter");
            choix = lireEntier("Votre choix : ");
            switch (choix) {
                case 1:
                    consulterAvecFiltre();
                    break;
                case 2:
                    int id = lireEntier("Numéro du conteneur : ");
                    String commentaire = lireTexte("Commentaire (facultatif) : ");
                    gestionSignalement.creerSignalement(citoyen, id, commentaire);
                    System.out.println(gestionSignalement.getMessage());
                    break;
                case 3:
                    afficherFicheDeTri();
                    break;
                case 4:
                    for (Signalement s : gestionSignalement.getSignalementsCitoyen(citoyen)) {
                        System.out.println(s);
                    }
                    break;
                default:
                    break;
            }
        } while (choix != 0);
    }

    /** BF5 : fiche de tri des trois types (tableau de String, vu au chapitre 1). */
    private static void afficherFicheDeTri() {
        String[] types = {Conteneur.TYPE_PLASTIQUE, Conteneur.TYPE_VERRE, Conteneur.TYPE_ORGANIQUE};
        for (int i = 0; i < types.length; i++) {
            System.out.println(types[i] + " : " + gestionConteneur.getFicheDeTri(types[i]));
        }
    }

    private static void menuAgent(AgentCollecte agent) {
        int choix;
        do {
            Tournee enCours = gestionTournee.getTourneeEnCours(agent);
            System.out.println();
            System.out.println("--- Menu Agent (" + agent.getNom() + ") ---");
            if (enCours != null) {
                System.out.println("Tournée en cours : " + enCours);
            }
            System.out.println("1. Consulter les conteneurs (filtre quartier / type)");
            System.out.println("2. Générer une tournée");
            System.out.println("3. Afficher ma tournée en cours");
            System.out.println("4. Valider la collecte d'un conteneur");
            System.out.println("5. Clôturer ma tournée");
            System.out.println("6. Mettre à jour le taux d'un conteneur");
            System.out.println("7. Statistiques");
            System.out.println("8. Notifications");
            System.out.println("0. Se déconnecter");
            choix = lireEntier("Votre choix : ");
            switch (choix) {
                case 1:
                    consulterAvecFiltre();
                    break;
                case 2:
                    System.out.println("Quartiers : " + gestionConteneur.getQuartiers());
                    gestionTournee.genererTournee(agent, lireTexte("Quartier : "));
                    System.out.println(gestionTournee.getMessage());
                    break;
                case 3:
                    if (enCours == null) {
                        System.out.println("Aucune tournée en cours.");
                    } else {
                        for (Collecte col : enCours.getCollectes()) {
                            System.out.println(col);
                        }
                    }
                    break;
                case 4:
                    Conteneur c = gestionConteneur.rechercherConteneur(lireEntier("Numéro du conteneur : "));
                    gestionTournee.validerCollecte(enCours, c);
                    System.out.println(gestionTournee.getMessage());
                    break;
                case 5:
                    gestionTournee.cloturerTournee(enCours);
                    System.out.println(gestionTournee.getMessage());
                    break;
                case 6:
                    int id = lireEntier("Numéro du conteneur : ");
                    gestionConteneur.mettreAJourTaux(id, lireReel("Taux constaté (0 à 100) : "));
                    System.out.println(gestionConteneur.getMessage());
                    break;
                case 7:
                    afficherStatistiques();
                    break;
                case 8:
                    for (String n : serviceNotification.getNotifications()) {
                        System.out.println(n);
                    }
                    break;
                default:
                    break;
            }
        } while (choix != 0);
    }

    private static void menuAdministrateur() {
        int choix;
        do {
            System.out.println();
            System.out.println("--- Menu Administrateur ---");
            System.out.println("1. Afficher tous les conteneurs");
            System.out.println("2. Ajouter un conteneur");
            System.out.println("3. Modifier un conteneur");
            System.out.println("4. Supprimer un conteneur");
            System.out.println("5. Statistiques");
            System.out.println("0. Se déconnecter");
            choix = lireEntier("Votre choix : ");
            switch (choix) {
                case 1:
                    afficherListe(gestionConteneur.getConteneurs());
                    break;
                case 2:
                    String type = lireTexte("Type (Plastique / Verre / Organique) : ");
                    String adresse = lireTexte("Adresse : ");
                    String quartier = lireTexte("Quartier : ");
                    double capacite = lireReel("Capacité en litres : ");
                    double taux = lireReel("Taux de remplissage (0 à 100) : ");
                    String texteDate = lireTexte("Date de dernière collecte jj/mm/aaaa (vide = aujourd'hui) : ");
                    LocalDate date = gestionConteneur.lireDate(texteDate);
                    if (texteDate.trim().length() > 0 && date == null) {
                        System.out.println("Date invalide : utilisez le format jj/mm/aaaa.");
                    } else {
                        gestionConteneur.ajouterConteneur(type, adresse, quartier, capacite, taux, date);
                        System.out.println(gestionConteneur.getMessage());
                    }
                    break;
                case 3:
                    int idModif = lireEntier("Numéro du conteneur : ");
                    gestionConteneur.modifierConteneur(idModif, lireTexte("Nouvelle adresse : "),
                            lireTexte("Nouveau quartier : "), lireReel("Nouvelle capacité : "),
                            lireReel("Nouveau taux : "));
                    System.out.println(gestionConteneur.getMessage());
                    break;
                case 4:
                    gestionConteneur.supprimerConteneur(lireEntier("Numéro du conteneur : "));
                    System.out.println(gestionConteneur.getMessage());
                    break;
                case 5:
                    afficherStatistiques();
                    break;
                default:
                    break;
            }
        } while (choix != 0);
    }

    // =====================================================================
    // Tests automatiques des règles de gestion
    // =====================================================================

    /** Affiche [OK] ou [ÉCHEC] pour un test. */
    private static void verifier(String description, boolean condition) {
        if (condition) {
            nbOk++;
            System.out.println("  [OK]     " + description);
        } else {
            nbEchecs++;
            System.out.println("  [ÉCHEC]  " + description);
        }
    }

    /** Ajoute un conteneur par le gestionnaire et retourne l'objet créé (le dernier de la liste). */
    private static Conteneur ajouter(String type, String quartier, double capacite, double taux, int joursDepuisCollecte) {
        gestionConteneur.ajouterConteneur(type, "Adresse test", quartier, capacite, taux,
                LocalDate.now().minusDays(joursDepuisCollecte));
        ArrayList<Conteneur> liste = gestionConteneur.getConteneurs();
        return liste.get(liste.size() - 1);
    }

    private static void lancerTests() {
        nbOk = 0;
        nbEchecs = 0;
        initialiser(false);
        donneesChargees = false;   // les tests remplacent les données : on les rechargera   // données vierges : les résultats ne dépendent pas des données de test
        Citoyen c1 = new Citoyen("Test Un", "un@test.tn", "x");
        Citoyen c2 = new Citoyen("Test Deux", "deux@test.tn", "x");
        AgentCollecte agent = new AgentCollecte("Agent Test", "agent@test.tn", "x");
        AgentCollecte agent2 = new AgentCollecte("Agent Deux", "agent2@test.tn", "x");
        gestionAuth.ajouterUtilisateur(c1);
        gestionAuth.ajouterUtilisateur(agent);

        System.out.println("\n--- BF1 : authentification ---");
        verifier("bon email + bon mot de passe -> connecté", gestionAuth.authentifier("un@test.tn", "x") != null);
        verifier("mauvais mot de passe -> refusé", gestionAuth.authentifier("un@test.tn", "faux") == null);
        verifier("rôle obtenu par polymorphisme : " + agent.getRole(), agent.getRole().equals(Utilisateur.ROLE_AGENT));

        System.out.println("\n--- RG3 / RG4 : calcul de la priorité ---");
        Conteneur p = ajouter(Conteneur.TYPE_PLASTIQUE, "Korba", 240, 60, 0);
        Conteneur v = ajouter(Conteneur.TYPE_VERRE, "Korba", 1000, 60, 0);
        Conteneur o = ajouter(Conteneur.TYPE_ORGANIQUE, "Korba", 660, 50, 4);
        verifier("Plastique T=60, S=0 -> P = 60 (obtenu " + p.calculerPriorite() + ")", p.calculerPriorite() == 60);
        verifier("Verre T=60 -> P = 1,5 x 60 = 90 (obtenu " + v.calculerPriorite() + ")", v.calculerPriorite() == 90);
        verifier("Organique T=50, J=4 -> P = 50 x 1,4 = 70 (obtenu " + o.calculerPriorite() + ")", o.calculerPriorite() == 70);
        Conteneur plein = ajouter(Conteneur.TYPE_VERRE, "Nabeul", 1000, 90, 0);
        verifier("Verre T=90 -> 135 plafonné à 100 (RG4)", plein.calculerPriorite() == 100);

        System.out.println("\n--- RG9 / RG5 / RG1 : signalements ---");
        Conteneur s75 = ajouter(Conteneur.TYPE_PLASTIQUE, "Nabeul", 240, 75, 1);
        verifier("1er signalement de c1 accepté", gestionSignalement.creerSignalement(c1, s75.getId(), "plein") != null);
        verifier("S=1 -> P = 75 + 5 = 80", s75.calculerPriorite() == 80);
        verifier("RG5 : P >= 80 -> agent prévenu (1 notification)", serviceNotification.getNotifications().size() == 1 && s75.isAgentPrevenu());
        verifier("RG9 : 2e signalement de c1 sur le même conteneur refusé",
                gestionSignalement.creerSignalement(c1, s75.getId(), "") == null);
        System.out.println("           message : " + gestionSignalement.getMessage());
        verifier("signalement par un autre citoyen accepté (commentaire facultatif)",
                gestionSignalement.creerSignalement(c2, s75.getId(), null) != null);
        verifier("RG5 : pas de 2e notification avant la collecte", serviceNotification.getNotifications().size() == 1);
        verifier("conteneur introuvable -> refusé", gestionSignalement.creerSignalement(c1, 9999, "") == null);

        System.out.println("\n--- RG2 / RG4 / RG8 : génération de la tournée ---");
        Conteneur egalAncien = ajouter(Conteneur.TYPE_PLASTIQUE, "Hammamet", 240, 70, 10);
        Conteneur egalRecent = ajouter(Conteneur.TYPE_PLASTIQUE, "Hammamet", 240, 70, 1);
        Conteneur haut = ajouter(Conteneur.TYPE_PLASTIQUE, "Hammamet", 240, 95, 1);
        Conteneur bas = ajouter(Conteneur.TYPE_PLASTIQUE, "Hammamet", 240, 30, 1);
        Tournee t = gestionTournee.genererTournee(agent, "Hammamet");
        verifier("tournée générée", t != null);
        verifier("RG4 : conteneur à P=30 exclu (seuil 50)", !t.contientConteneur(bas));
        verifier("RG8 : seulement des conteneurs du quartier (3 conteneurs)", t.getConteneurs().size() == 3);
        verifier("tri décroissant : P=95 en premier", t.getConteneurs().get(0).getId() == haut.getId());
        verifier("RG2 : à égalité (70), le moins récemment collecté passe avant",
                t.getConteneurs().get(1).getId() == egalAncien.getId() && t.getConteneurs().get(2).getId() == egalRecent.getId());
        verifier("une seule tournée en cours par agent", gestionTournee.genererTournee(agent, "Korba") == null);
        verifier("une seule tournée en cours par quartier", gestionTournee.genererTournee(agent2, "Hammamet") == null);
        verifier("quartier sans conteneur urgent -> « aucune collecte nécessaire »",
                gestionTournee.genererTournee(agent2, "Quartier vide") == null);
        System.out.println("           message : " + gestionTournee.getMessage());

        System.out.println("\n--- RG10 : intégrité des conteneurs ---");
        verifier("capacité 0 refusée", !gestionConteneur.ajouterConteneur(Conteneur.TYPE_VERRE, "Rue", "Korba", 0, 10, null));
        verifier("taux 120 refusé", !gestionConteneur.ajouterConteneur(Conteneur.TYPE_VERRE, "Rue", "Korba", 100, 120, null));
        verifier("adresse vide refusée", !gestionConteneur.ajouterConteneur(Conteneur.TYPE_VERRE, " ", "Korba", 100, 10, null));
        verifier("type inconnu refusé", !gestionConteneur.ajouterConteneur("Carton", "Rue", "Korba", 100, 10, null));
        verifier("saisie « abc » convertie en -1", gestionConteneur.lireNombre("abc") == -1);
        verifier("saisie « 12,5 » convertie en 12.5", gestionConteneur.lireNombre("12,5") == 12.5);
        verifier("date « 31/02/2026 » refusée", gestionConteneur.lireDate("31/02/2026") == null);
        verifier("suppression refusée : conteneur dans une tournée en cours", !gestionConteneur.supprimerConteneur(haut.getId()));
        verifier("suppression acceptée : conteneur hors tournée", gestionConteneur.supprimerConteneur(bas.getId()));

        System.out.println("\n--- RG6 : validation d'une collecte ---");
        verifier("conteneur absent de la tournée -> refusé", !gestionTournee.validerCollecte(t, s75));
        double volumeAttendu = 240 * 95 / 100.0;
        verifier("validation acceptée", gestionTournee.validerCollecte(t, haut));
        verifier("volume V = 240 x 95 / 100 = " + volumeAttendu + " L", t.rechercherCollecte(haut).getVolume() == volumeAttendu);
        verifier("taux remis à 0", haut.getTauxRemplissage() == 0);
        verifier("date de dernière collecte = aujourd'hui", haut.getDateDerniereCollecte().equals(LocalDate.now()));
        verifier("double validation refusée", !gestionTournee.validerCollecte(t, haut));

        System.out.println("\n--- RG1 / RG5 / RG9 après une collecte ---");
        Tournee tn = gestionTournee.genererTournee(agent2, "Nabeul");
        verifier("tournée de Nabeul générée (agent 2)", tn != null && tn.contientConteneur(s75));
        gestionTournee.validerCollecte(tn, s75);
        verifier("RG1 : signalements désactivés (S = 0)", s75.nbSignalementsActifs() == 0);
        verifier("RG5 : agentPrevenu remis à faux", !s75.isAgentPrevenu());
        verifier("RG9 : c1 peut de nouveau signaler ce conteneur",
                gestionSignalement.creerSignalement(c1, s75.getId(), "") != null);

        System.out.println("\n--- RG7 : clôture et report ---");
        verifier("tournée de Nabeul encore en cours (le verre plein n'est pas validé)", tn.estEnCours());
        gestionTournee.validerCollecte(tn, plein);
        verifier("tous validés -> tournée terminée automatiquement", tn.estTerminee());
        gestionConteneur.mettreAJourTaux(egalRecent.getId(), 10);   // BF8 : P devient 10 (< 50)
        verifier("clôture à la demande de l'agent", gestionTournee.cloturerTournee(t));
        verifier("2 conteneurs non validés reportés", gestionTournee.getConteneursReportes().size() == 2);
        verifier("validation refusée sur une tournée terminée", !gestionTournee.validerCollecte(t, egalAncien));
        Tournee suivante = gestionTournee.genererTournee(agent, "Hammamet");
        verifier("le reporté à P=10 revient dans la tournée suivante",
                suivante != null && suivante.contientConteneur(egalRecent));

        System.out.println("\n--- BF10 : statistiques ---");
        double volumeVerre = 1000 * 90 / 100.0;
        verifier("volume Verre = " + volumeVerre + " L", gestionStatistiques.calculerVolumeCollecte(Conteneur.TYPE_VERRE) == volumeVerre);
        verifier("3 conteneurs collectés", gestionStatistiques.calculerNombreConteneursCollectes() == 3);
        afficherStatistiques();

        System.out.println("\n--- Performance : génération d'une tournée en moins d'une seconde ---");
        for (int i = 0; i < 2000; i++) {
            ajouter(Conteneur.TYPE_ORGANIQUE, "Grand quartier", 660, 40 + (i % 60), i % 15);
        }
        // NOUVEAU (hors cours) : System.currentTimeMillis()
        // Explication : renvoie l'heure actuelle en millisecondes. La différence entre deux
        //   appels donne la durée d'un traitement (ici : moins de 1000 ms exigées).
        // À rechercher : "java System.currentTimeMillis mesurer temps d'exécution"
        long debut = System.currentTimeMillis();
        Tournee grande = gestionTournee.genererTournee(agent2, "Grand quartier");
        long duree = System.currentTimeMillis() - debut;
        verifier("tournée de " + grande.getConteneurs().size() + " conteneurs générée en " + duree + " ms", duree < 1000);

        System.out.println("\nRÉSULTAT : " + nbOk + " test(s) OK, " + nbEchecs + " échec(s).");
    }
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier :
 *  1. System.currentTimeMillis() : mesure de la durée de génération (exigence de performance).
 *  2. Cast (int) d'un double dans lireEntier (même notion que dans Conteneur).
 * Notions du cours : Scanner + piège nextLine (on lit toujours des lignes), do-while,
 *  switch, static, interfaces, instanceof/cast « pertinent » (après getRole()), toString.
 * ===================================================================== */
