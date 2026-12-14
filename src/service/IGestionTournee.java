package service;

import java.util.ArrayList;

import model.AgentCollecte;
import model.Collecte;
import model.Conteneur;
import model.Tournee;

/**
 * Contrat du gestionnaire des tournées (BF6, BF7, RG2, RG4, RG6, RG7).
 */
public interface IGestionTournee {

    // BF6 : génère la tournée d'un agent dans un quartier (null si refus ou tournée vide)
    Tournee genererTournee(AgentCollecte agent, String quartier);

    // RG2 : tri par priorité décroissante ; à égalité, le moins récemment collecté d'abord
    ArrayList<Conteneur> trierParPriorite(ArrayList<Conteneur> conteneurs);

    // BF7 + RG6 : valide la collecte d'un conteneur de la tournée
    boolean validerCollecte(Tournee tournee, Conteneur conteneur);

    // RG7 : clôture la tournée à la demande de l'agent
    boolean cloturerTournee(Tournee tournee);

    // RG10 : vrai si ce conteneur fait partie d'une tournée EN_COURS
    boolean estDansTourneeEnCours(Conteneur conteneur);

    // Tournée EN_COURS de cet agent (null s'il n'en a pas)
    Tournee getTourneeEnCours(AgentCollecte agent);

    // Toutes les tournées
    ArrayList<Tournee> getTournees();

    // Toutes les collectes validées (utilisées par les statistiques)
    ArrayList<Collecte> getCollectesValidees();

    // RG7 : conteneurs non validés qui seront ajoutés à la prochaine tournée de leur quartier
    ArrayList<Conteneur> getConteneursReportes();

    // Dernier message (erreur ou confirmation)
    String getMessage();
}

/* RÉCAPITULATIF — notions NOUVELLES (hors cours) : aucune. */
