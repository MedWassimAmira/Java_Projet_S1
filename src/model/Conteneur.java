package model;

//  API Date-Time
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
//  collection dynamique Arraylist
import java.util.ArrayList;

/**
 * Conteneur de déchets. Classe abstraite : seuls Plastique, Verre et Organique existent.
 * Chaque type calcule sa propre priorité (RG3) : c'est le cœur du polymorphisme du projet.
 */
//  classe abstraite
public abstract class Conteneur {

    // Constantes des règles de gestion
    //  seuils de priorité (« valeurs proposées par l'équipe » : faciles à changer ici)
    public static final double SEUIL_COLLECTE = 50;
    public static final double SEUIL_URGENCE = 80;
    public static final double PLAFOND = 100;
    // chaque signalement actif ajoute 5 points
    public static final double POINTS_PAR_SIGNALEMENT = 5;

    // Noms des types
    public static final String TYPE_PLASTIQUE = "Plastique";
    public static final String TYPE_VERRE = "Verre";
    public static final String TYPE_ORGANIQUE = "Organique";

    // Valeur de filtre qui signifie « pas de filtre » (tous les quartiers / tous les types)
    public static final String TOUS = "Tous";

    //  compteur private static (TD 3 référence de Courrier)
    private static int compteur = 0;

    // Attributs
    // Les sous-classes y accèdent par les getters : pas besoin de protected.
    private int id;
    private String adresse;
    private String quartier;          // RG8 : le secteur est le quartier
    private double capacite;          // en litres
    private double tauxRemplissage;   // de 0 à 100
    private LocalDate dateDerniereCollecte;
    private boolean agentPrevenu;     // RG5

    // Association Conteneur 1 — 0 Signalement (diagramme de classes).

    private ArrayList<Signalement> signalements;

    //Constructeur sans paramètre : conteneur vide, collecté aujourd'hui.
    public Conteneur() {
        compteur++;
        this.id = compteur;
        this.adresse = "";
        this.quartier = "";
        this.capacite = 0;
        this.tauxRemplissage = 0;
        this.dateDerniereCollecte = LocalDate.now();
        this.agentPrevenu = false;
        this.signalements = new ArrayList<Signalement>();
    }

    // Constructeur paramétré. Les contrôles de saisie (RG10) sont faits par GestionnaireConteneur. */
    public Conteneur(String adresse, String quartier, double capacite, double tauxRemplissage,
                     LocalDate dateDerniereCollecte) {
        compteur++;
        this.id = compteur;
        this.adresse = adresse;
        this.quartier = quartier;
        this.capacite = capacite;
        this.tauxRemplissage = tauxRemplissage;
        this.dateDerniereCollecte = dateDerniereCollecte;
        this.agentPrevenu = false;
        this.signalements = new ArrayList<Signalement>();
    }


    // Méthodes abstraites : chaque sous-classe DOIT les redéfinir

    // priorité de collecte, entre 0 et 100. Formule propre à chaque type
    public abstract double calculerPriorite();

    //
     // Nom du type de déchet ("Plastique", "Verre" ou "Organique").
     // par rapport au diagramme : permet de filtrer par type et de faire des statistiques
     //SANS tester le type exact avec instanceof (consigne du TD 3).

    public abstract String getType();

    // BF5 : fiche de tri, c'est-à-dire les déchets acceptés dans ce type de conteneur. */
    public abstract String getDechetsAcceptes();


    // Méthodes concrètes du diagramme de classes


    /** Ajoute un signalement à ce conteneur (association Conteneur — Signalement). */
    public void ajouterSignalement(Signalement s) {
        this.signalements.add(s);
    }

    // RG1 : nombre de signalements encore actifs (S dans les formules RG3)
    public int nbSignalementsActifs() {
        int nb = 0;
        // Vu en cours : boucle for-each (questions de réflexion n° 11)
        for (Signalement s : this.signalements) {
            if (s.isActif()) {
                nb++;
            }
        }
        return nb;
    }

    // J dans la formule de l'organique : jours écoulés depuis la dernière collecte. */
    public int joursDepuisCollecte() {
        if (this.dateDerniereCollecte == null) {
            return 0;
        }

        long jours = ChronoUnit.DAYS.between(this.dateDerniereCollecte, LocalDate.now());
        //  conversion explicite d'un type primitif (cast (int))
        // Explication : DAYS.between renvoie un long (entier sur 8 octets) ; le diagramme
        //   demande un int. (int) convertit le long en int. Sans risque ici (quelques jours).
        return (int) jours;
    }


    // Méthodes utilitaires (ajoutées, utilisées par les sous-classes et les gestionnaires)


    //RG4 : plafond P = min(100, ...). Écrit avec un if conditionnelle
    protected double plafonner(double priorite) {
        if (priorite > PLAFOND) {
            return PLAFOND;
        }
        return priorite;
    }

    //** RG4 : vrai si la priorité atteint le seuil de collecte (50).
    public boolean doitEtreCollecte() {
        return calculerPriorite() >= SEUIL_COLLECTE;
    }

    // RG4 / RG5 : vrai si la priorité atteint le seuil d'urgence (80).
    public boolean estUrgent() {
        return calculerPriorite() >= SEUIL_URGENCE;
    }

    // RG6 : volume collecté V = capacité × T / 100 (en litres).
    public double calculerVolume() {
        return this.capacite * this.tauxRemplissage / 100;
    }

    // RG9 : vrai si ce citoyen a un signalement encore ACTIF sur ce conteneur.
    public boolean estSignalePar(Citoyen citoyen) {
        for (Signalement s : this.signalements) {
            // On compare les identifiants (deux objets différents = deux citoyens différents)
            if (s.isActif() && s.getCitoyen().getId() == citoyen.getId()) {
                return true;
            }
        }
        return false;
    }

    //
     //RG6 : remise à zéro après une collecte validée.
     //Taux à 0, date de dernière collecte mise à jour, signalements désactivés (RG1),
     //agentPrevenu remis à faux (RG5).

    public void viderApresCollecte(LocalDate dateCollecte) {
        this.tauxRemplissage = 0;
        this.dateDerniereCollecte = dateCollecte;
        // RG1 : la validation de la collecte désactive les signalements
        for (Signalement s : this.signalements) {
            s.desactiver();
        }
        // RG5 : l'agent pourra de nouveau être prévenu après cette collecte
        this.agentPrevenu = false;
    }


    // Getters / setters (vu en cours : accesseurs). Pas de setId (identifiant fixe).
    public int getId() {
        return this.id;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getQuartier() {
        return this.quartier;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    public double getCapacite() {
        return this.capacite;
    }

    public void setCapacite(double capacite) {
        this.capacite = capacite;
    }

    public double getTauxRemplissage() {
        return this.tauxRemplissage;
    }

    public void setTauxRemplissage(double tauxRemplissage) {
        this.tauxRemplissage = tauxRemplissage;
    }

    public LocalDate getDateDerniereCollecte() {
        return this.dateDerniereCollecte;
    }

    public void setDateDerniereCollecte(LocalDate dateDerniereCollecte) {
        this.dateDerniereCollecte = dateDerniereCollecte;
    }

    public boolean isAgentPrevenu() {
        return this.agentPrevenu;
    }

    // Appelée dans le diagramme de séquence : setAgentPrevenu(true) (RG5)
    public void setAgentPrevenu(boolean agentPrevenu) {
        this.agentPrevenu = agentPrevenu;
    }

    public ArrayList<Signalement> getSignalements() {
        return this.signalements;
    }

    /** Priorité arrondie à 1 décimale, pour l'affichage uniquement. */
    public double getPrioriteArrondie() {

        // NOUVEAU : Math.round
        // Explication : arrondit à l'entier le plus proche. ×10 puis /10.0 garde 1 décimale
        //   (évite d'afficher 97.35000000000001 à cause des calculs sur les double).
        return Math.round(calculerPriorite() * 10) / 10.0;
    }

    @Override
    public String toString() {
        // Vu en cours : DateTimeFormatter.ofPattern("dd/MM/yyyy") (format jj/mm/aaaa)
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String date = "";
        if (this.dateDerniereCollecte != null) {
            date = this.dateDerniereCollecte.format(f);
        }
        // getType() et calculerPriorite() : liaison dynamique (la version de la sous-classe s'exécute)
        return "N°" + this.id + " " + getType()
                + " | " + this.adresse + ", " + this.quartier
                + " | " + this.capacite + " L | taux " + this.tauxRemplissage + " %"
                + " | signalements actifs : " + nbSignalementsActifs()
                + " | dernière collecte : " + date
                + " | priorité : " + getPrioriteArrondie();
    }
}


