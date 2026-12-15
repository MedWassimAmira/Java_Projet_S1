package controller;

import java.time.LocalDate;

import model.Administrateur;
import model.AgentCollecte;
import model.Citoyen;
import model.Conteneur;
import model.Tournee;
import service.IGestionAuthentification;
import service.IGestionConteneur;
import service.IGestionSignalement;
import service.IGestionTournee;

/**
 * Remplit les collections au démarrage (persistance en mémoire uniquement).
 *
 * IDENTIFIANTS DE TEST :
 *   Citoyen        : amina@ecocollecte.tn   / citoyen123
 *   Citoyen        : youssef@ecocollecte.tn / citoyen123
 *   Agent          : sami@ecocollecte.tn    / agent123
 *   Agent          : hela@ecocollecte.tn    / agent123
 *   Administrateur : admin@ecocollecte.tn   / admin123
 */
public class DonneesTest {

    /**
     * Charge les utilisateurs, les conteneurs, quelques signalements et un historique
     * de tournées (pour que les statistiques ne soient pas vides).
     * Vu en cours : méthode static, appelée sans créer d'objet : DonneesTest.charger(...)
     */
    public static void charger(IGestionAuthentification auth, IGestionConteneur gc,
                               IGestionSignalement gs, IGestionTournee gt) {
        // ----- Utilisateurs (un par rôle, plus un second citoyen et un second agent) -----
        Citoyen amina = new Citoyen("Amina Ben Salah", "amina@ecocollecte.tn", "citoyen123");
        Citoyen youssef = new Citoyen("Youssef Trabelsi", "youssef@ecocollecte.tn", "citoyen123");
        AgentCollecte sami = new AgentCollecte("Sami Gharbi", "sami@ecocollecte.tn", "agent123");
        AgentCollecte hela = new AgentCollecte("Hela Jaziri", "hela@ecocollecte.tn", "agent123");
        Administrateur admin = new Administrateur("Leila Mansour", "admin@ecocollecte.tn", "admin123");
        auth.ajouterUtilisateur(amina);
        auth.ajouterUtilisateur(youssef);
        auth.ajouterUtilisateur(sami);
        auth.ajouterUtilisateur(hela);
        auth.ajouterUtilisateur(admin);

        LocalDate auj = LocalDate.now();

        // ----- Conteneurs (type, adresse, quartier, capacité en L, taux %, dernière collecte) -----
        // Korba
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Rue Habib Bourguiba", "Korba", 240, 85, auj.minusDays(2));
        int idBourguiba = dernierId(gc);   // gardé pour le signalement plus bas
        gc.ajouterConteneur(Conteneur.TYPE_VERRE, "Avenue de la République", "Korba", 1000, 40, auj.minusDays(10));
        gc.ajouterConteneur(Conteneur.TYPE_ORGANIQUE, "Marché municipal", "Korba", 660, 55, auj.minusDays(3));
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Rue de la Plage", "Korba", 360, 30, auj.minusDays(1));
        gc.ajouterConteneur(Conteneur.TYPE_ORGANIQUE, "Rue Ibn Khaldoun", "Korba", 240, 20, auj.minusDays(1));
        // Deux plastiques à priorité ÉGALE (80) : démonstration de RG2
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Place des Martyrs", "Korba", 240, 80, auj.minusDays(5));
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Rue Farhat Hached", "Korba", 360, 80, auj.minusDays(1));
        // Nabeul
        gc.ajouterConteneur(Conteneur.TYPE_VERRE, "Avenue Habib Thameur", "Nabeul", 1000, 60, auj.minusDays(7));
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Rue de Hammamet", "Nabeul", 240, 55, auj.minusDays(2));
        int idRueHammamet = dernierId(gc);
        gc.ajouterConteneur(Conteneur.TYPE_ORGANIQUE, "Souk de la poterie", "Nabeul", 660, 45, auj.minusDays(5));
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Avenue Taïeb Mhiri", "Nabeul", 360, 10, auj);
        // Hammamet
        gc.ajouterConteneur(Conteneur.TYPE_ORGANIQUE, "Avenue de la Paix", "Hammamet", 660, 70, auj.minusDays(2));
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Yasmine Hammamet", "Hammamet", 240, 75, auj.minusDays(3));
        gc.ajouterConteneur(Conteneur.TYPE_VERRE, "Médina", "Hammamet", 1000, 25, auj.minusDays(20));
        // La Marsa
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Corniche", "La Marsa", 360, 50, auj.minusDays(2));
        gc.ajouterConteneur(Conteneur.TYPE_VERRE, "Saf-Saf", "La Marsa", 1000, 34, auj.minusDays(8));
        gc.ajouterConteneur(Conteneur.TYPE_ORGANIQUE, "Rue du Maroc", "La Marsa", 240, 40, auj.minusDays(6));
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Avenue Habib Bourguiba", "La Marsa", 240, 45, auj.minusDays(4));
        // Kélibia
        gc.ajouterConteneur(Conteneur.TYPE_PLASTIQUE, "Port de pêche", "Kélibia", 240, 60, auj.minusDays(1));
        gc.ajouterConteneur(Conteneur.TYPE_VERRE, "Route du Fort", "Kélibia", 1000, 70, auj.minusDays(4));

        // ----- Historique pour les statistiques (réalisé par l'agent Hela) -----
        // Hammamet : tournée complètement validée -> terminée automatiquement (RG7)
        Tournee t1 = gt.genererTournee(hela, "Hammamet");
        if (t1 != null) {
            for (int i = 0; i < t1.getConteneurs().size(); i++) {
                gt.validerCollecte(t1, t1.getConteneurs().get(i));
            }
        }
        // La Marsa : on valide les deux premiers, puis clôture -> le reste est reporté (RG7)
        Tournee t2 = gt.genererTournee(hela, "La Marsa");
        if (t2 != null) {
            for (int i = 0; i < t2.getConteneurs().size() && i < 2; i++) {
                gt.validerCollecte(t2, t2.getConteneurs().get(i));
            }
            gt.cloturerTournee(t2);
        }

        // ----- Signalements (après l'historique pour qu'ils restent actifs) -----
        // Korba, Rue Habib Bourguiba : 85 + 5 = 90 -> urgent, l'agent est prévenu (RG5)
        gs.creerSignalement(youssef, idBourguiba, "Le conteneur déborde depuis hier soir.");
        // Nabeul, Rue de Hammamet : 55 + 5 = 60
        gs.creerSignalement(amina, idRueHammamet, "Presque plein.");
    }

    /** Identifiant du dernier conteneur ajouté (le dernier de la liste). */
    private static int dernierId(IGestionConteneur gc) {
        return gc.getConteneurs().get(gc.getConteneurs().size() - 1).getId();
    }
}

/* RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier : aucune. */
