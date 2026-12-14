package model;

/**
 * Agent de collecte : génère sa tournée, valide les collectes, met à jour les taux,
 * consulte les statistiques.
 */
// héritage avec extends
public class AgentCollecte extends Utilisateur {

    // Constructeur sans paramètre
    public AgentCollecte() {
        super();
    }

    // Constructeur paramétré.
    public AgentCollecte(String nom, String email, String motDePasse) {
        super(nom, email, motDePasse);
    }

    // redéfinition d'une méthode abstraite
    @Override
    public String getRole() {
        return ROLE_AGENT;
    }
}


