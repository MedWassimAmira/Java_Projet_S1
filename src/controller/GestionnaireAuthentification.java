package controller;

import java.util.ArrayList;

import model.Utilisateur;
import service.IGestionAuthentification;

/**
 * Gère la liste des utilisateurs et la connexion (BF1).
 */
// Vu en cours : une classe du controller implémente l'interface du service
// (questions de réflexion n° 19 : ProduitController implements IGestionProduit)
public class GestionnaireAuthentification implements IGestionAuthentification {

    // Vu en cours : liste polymorphique ArrayList<ClasseMère>, qui contient des Citoyen,
    // des AgentCollecte et des Administrateur (TD 3 : ArrayList<Courrier>)
    private ArrayList<Utilisateur> utilisateurs;
    private Utilisateur utilisateurConnecte;
    private String message;

    public GestionnaireAuthentification() {
        this.utilisateurs = new ArrayList<Utilisateur>();
        this.utilisateurConnecte = null;
        this.message = "";
    }

    @Override
    public void ajouterUtilisateur(Utilisateur u) {
        this.utilisateurs.add(u);
    }

    @Override
    public boolean verifierIdentifiants(String email, String motDePasse) {
        return rechercherParIdentifiants(email, motDePasse) != null;
    }

    @Override
    public Utilisateur authentifier(String email, String motDePasse) {
        // Contrôle de saisie : champs obligatoires
        if (email == null || email.trim().length() == 0) {
            this.message = "Veuillez saisir votre adresse email.";
            return null;
        }
        if (motDePasse == null || motDePasse.length() == 0) {
            this.message = "Veuillez saisir votre mot de passe.";
            return null;
        }
        Utilisateur u = rechercherParIdentifiants(email, motDePasse);
        if (u == null) {
            this.message = "Email ou mot de passe incorrect.";
            return null;
        }
        this.utilisateurConnecte = u;
        // getRole() : liaison dynamique, chaque sous-classe donne son propre rôle
        this.message = "Bienvenue " + u.getNom() + " (" + u.getRole() + ").";
        return u;
    }

    @Override
    public void deconnecter(Utilisateur utilisateur) {
        this.utilisateurConnecte = null;
        this.message = "Au revoir " + utilisateur.getNom() + ".";
    }

    @Override
    public Utilisateur getUtilisateurConnecte() {
        return this.utilisateurConnecte;
    }

    @Override
    public String getMessage() {
        return this.message;
    }

    /** Parcourt la liste et retourne l'utilisateur correspondant, ou null. */
    private Utilisateur rechercherParIdentifiants(String email, String motDePasse) {
        if (email == null || motDePasse == null) {
            return null;
        }
        // Vu en cours : parcours d'une ArrayList avec for, size() et get(i) (chapitre 4)
        for (int i = 0; i < this.utilisateurs.size(); i++) {
            Utilisateur u = this.utilisateurs.get(i);
            // NOUVEAU (hors cours) : trim() et equalsIgnoreCase() sur une String
            // Explication : trim() enlève les espaces au début et à la fin (« ami@x.tn  »).
            //   equalsIgnoreCase compare deux textes sans tenir compte des majuscules :
            //   une adresse email ne dépend pas de la casse. Le mot de passe, lui, est
            //   comparé avec equals (casse respectée).
            // À rechercher : "java String trim", "java equals vs equalsIgnoreCase"
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getMotDePasse().equals(motDePasse)) {
                return u;
            }
        }
        return null;
    }
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier :
 *  1. String.trim() et String.equalsIgnoreCase().
 *     Alternative proche du cours : equals seul (mais « Amina@… » serait refusé).
 * Notions du cours : implements, @Override, ArrayList polymorphique, for, liaison dynamique.
 * ===================================================================== */
