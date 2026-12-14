package service;

import java.time.LocalDate;
import java.util.ArrayList;

import model.Conteneur;

/**
 * Contrat du gestionnaire des conteneurs (BF2, BF8, BF9, RG10).
 * Vu en cours : interface dans le package service (annexe IGestionProduit).
 */
public interface IGestionConteneur {

    // BF2 : conteneurs filtrés par quartier et par type (Conteneur.TOUS = pas de filtre).
    // Le diagramme écrit List<Conteneur> : on garde ArrayList, comme au chapitre « Collection d'objets ».
    ArrayList<Conteneur> consulterConteneurs(String quartier, String type);

    // BF9 : ajouter un conteneur déjà créé (avec contrôle RG10)
    boolean ajouterConteneur(Conteneur conteneur);

    // BF9 : créer puis ajouter un conteneur selon le type demandé.
    // Vu en cours : SURCHARGE (même nom, paramètres différents), comme
    // ajouterProduit(Produit p) / ajouterProduit(String type) de IGestionProduit.
    boolean ajouterConteneur(String type, String adresse, String quartier, double capacite,
                             double taux, LocalDate dateDerniereCollecte);

    // BF9 : modifier un conteneur. Le diagramme écrit modifierConteneur(conteneur) ;
    // on passe l'identifiant et les nouvelles valeurs pour pouvoir les CONTRÔLER (RG10)
    // AVANT de modifier l'objet.
    boolean modifierConteneur(int id, String adresse, String quartier, double capacite, double taux);

    // BF9 + RG10 : refusé si le conteneur est dans une tournée en cours
    boolean supprimerConteneur(int id);

    // Recherche par identifiant (null si introuvable)
    Conteneur rechercherConteneur(int id);

    // BF8 : l'agent met à jour le taux constaté lors de son passage
    boolean mettreAJourTaux(int id, double taux);

    // RG10 : contrôle des données. Retourne "" si tout est correct, sinon le message d'erreur.
    String verifierDonnees(String adresse, String quartier, double capacite, double taux);

    // Contrôle de saisie : convertit un texte en nombre (retourne -1 si ce n'est pas un nombre)
    double lireNombre(String texte);

    // Contrôle de saisie : convertit un texte jj/mm/aaaa en date (retourne null si invalide)
    LocalDate lireDate(String texte);

    // BF5 : fiche de tri d'un type (texte donné par getDechetsAcceptes(), polymorphisme)
    String getFicheDeTri(String type);

    // Liste de tous les conteneurs
    ArrayList<Conteneur> getConteneurs();

    // Liste des quartiers (sans doublon), pour les listes déroulantes
    ArrayList<String> getQuartiers();

    // RG10 : le gestionnaire des conteneurs doit connaître les tournées en cours
    void setGestionTournee(IGestionTournee gestionTournee);

    // Dernier message (erreur ou confirmation) à afficher dans l'interface
    String getMessage();
}

/* RÉCAPITULATIF — notions NOUVELLES (hors cours) : aucune. */
