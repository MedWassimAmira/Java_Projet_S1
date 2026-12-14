package service;

import model.Utilisateur;

/**
 * Contrat du gestionnaire d'authentification (BF1 : authentification par rôle).
 * Vu en cours : interface placée dans le package service, implémentée par une classe
 * du package controller (annexe IGestionProduit / ProduitController).
 * Les méthodes d'une interface sont implicitement public et abstract.
 */
public interface IGestionAuthentification {

    // Ajoute un utilisateur à la liste (utilisé pour charger les données de test)
    void ajouterUtilisateur(Utilisateur u);

    // Diagramme de classes : retourne l'utilisateur connecté, ou null si échec
    Utilisateur authentifier(String email, String motDePasse);

    // Diagramme de classes : vrai si l'email et le mot de passe correspondent à un utilisateur
    boolean verifierIdentifiants(String email, String motDePasse);

    // Diagramme de classes : termine la session de l'utilisateur
    void deconnecter(Utilisateur utilisateur);

    // Utilisateur actuellement connecté (null si personne)
    Utilisateur getUtilisateurConnecte();

    // Dernier message (erreur ou confirmation) à afficher dans l'interface
    String getMessage();
}

/* RÉCAPITULATIF — notions NOUVELLES (hors cours) : aucune. */
