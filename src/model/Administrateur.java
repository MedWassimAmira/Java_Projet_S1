package model;

/**
 * Administrateur : ajoute, modifie et supprime les conteneurs, consulte les statistiques.
 */

public class Administrateur extends Utilisateur {

    // Constructeur sans paramètre
    public Administrateur() {
        super();
    }

    // Constructeur paramétré.
    public Administrateur(String nom, String email, String motDePasse) {
        super(nom, email, motDePasse);
    }

    //  redéfinition d'une méthode abstraite
    @Override
    public String getRole() {
        return ROLE_ADMIN;
    }
}

