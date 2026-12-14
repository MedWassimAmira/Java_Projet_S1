package service;

import java.util.ArrayList;

import model.Citoyen;
import model.Conteneur;
import model.Signalement;

/**
 * Contrat du gestionnaire des signalements (BF3, RG1, RG5, RG9).
 * Les méthodes suivent le diagramme de classes et le diagramme de séquence.
 */
public interface IGestionSignalement {

    // Diagramme de séquence, message 2 : crée le signalement (null si refusé, voir getMessage())
    Signalement creerSignalement(Citoyen citoyen, int idConteneur, String commentaire);

    // Diagramme de séquence, message 9 : ajoute le signalement à la liste
    void enregistrerSignalement(Signalement signalement);

    // Recalcule la priorité du conteneur (cas inclus « Calculer la priorité »)
    double recalculerPriorite(Conteneur conteneur);

    // RG5 : vrai si P >= 80 ET l'agent n'a pas encore été prévenu depuis la dernière collecte
    boolean verifierUrgence(Conteneur conteneur);

    // RG9 (diagramme de séquence, message 5) : ce citoyen a-t-il déjà signalé ce conteneur ?
    boolean dejaSignale(Citoyen citoyen, Conteneur conteneur);

    // Tous les signalements
    ArrayList<Signalement> getSignalements();

    // Les signalements d'un citoyen (écran « Mes signalements »)
    ArrayList<Signalement> getSignalementsCitoyen(Citoyen citoyen);

    // Dernier message (erreur ou confirmation)
    String getMessage();
}

/* RÉCAPITULATIF — notions NOUVELLES (hors cours) : aucune. */
