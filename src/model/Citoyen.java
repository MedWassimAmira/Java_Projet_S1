package model;

/**
 * Citoyen : consulte les conteneurs, signale un conteneur plein, lit la fiche de tri.
 */
// héritage avec extends
public class Citoyen extends Utilisateur {

    // Constructeur sans paramètre
    public Citoyen() {
        //   super(...) en première instruction du constructeur
        super();
    }

    // Constructeur paramétré
    public Citoyen(String nom, String email, String motDePasse) {
        super(nom, email, motDePasse);
    }

    //  redéfinition d'une méthode abstraite
    @Override
    public String getRole() {
        return ROLE_CITOYEN;
    }
}


