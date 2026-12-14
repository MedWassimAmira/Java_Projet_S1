package model;

/**
 * Utilisateur de l'application EcoCollecte (acteur abstrait du diagramme de cas d'utilisation).
 * On ne crée jamais un « utilisateur » tout court : seulement un Citoyen, un AgentCollecte
 * ou un Administrateur.
 */
// Vu en cours : classe abstraite (TD 3, classe Courrier) — new Utilisateur(...) est interdit
public abstract class Utilisateur {

    // Vu en cours : constantes avec final + donnée partagée avec static (chapitre « Paradigme objet »)
    public static final String ROLE_CITOYEN = "Citoyen";
    public static final String ROLE_AGENT = "Agent de collecte";
    public static final String ROLE_ADMIN = "Administrateur";

    // Vu en cours : compteur private static pour générer l'identifiant
    private static int compteur = 0;

    // reste desattributs
    private int id;
    private String nom;
    private String email;
    private String motDePasse;

    /** Constructeur sans paramètre  */
    public Utilisateur() {
        compteur++;
        this.id = compteur;
        this.nom = "";
        this.email = "";
        this.motDePasse = "";
    }

    /** Constructeur paramétré. L'identifiant est attribué automatiquement. */
    public Utilisateur(String nom, String email, String motDePasse) {
        compteur++;
        this.id = compteur;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    //  méthode abstraite  — chaque sous-classe donne son rôle.
    // Ainsi la vue connaît le rôle sans tester le type exact avec instanceof.
    public abstract String getRole();

    // Getters / setters
    // Pas de setId : l'identifiant ne change jamais (comme la référence du TD 3).
    public int getId() {

        return this.id;
    }

    public String getNom() {
        return this.nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return this.motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    //  redéfinition de toString avec @Override
    @Override
    public String toString() {
        // getRole() est abstraite ici : c'est la version de la sous-classe qui s'exécute
        //  liaison dynamique
        return this.nom + " (" + getRole() + ") - " + this.email;
    }
}

