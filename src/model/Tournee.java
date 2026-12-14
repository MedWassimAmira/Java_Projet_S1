package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
  Tournée de collecte : réalisée par un agent, à une date, dans un quartier (RG8),
 *avec une liste ORDONNÉE de conteneurs (« contient {ordered} »), en cours ou terminée.
 */
public class Tournee {

    //  compteur private static
    private static int compteur = 0;

    // Attributs
    private int id;
    private LocalDate date;
    private String statut;   // StatutTournee.EN_COURS ou StatutTournee.TERMINEE

    // Ajouts nécessaires aux associations du diagramme :
    private AgentCollecte agent;   // association « réalise » (1 agent)
    private String quartier;       // Regle8 : le secteur de la tournée est un quartier
    // « contient {ordered} » : une ArrayList garde l'ordre d'ajout (indicee 0, 1, 2…)
    private ArrayList<Conteneur> conteneurs;
    // Objets de la classe d'association Collecte (un par conteneur de la tournée)
    private ArrayList<Collecte> collectes;

    // Constructeur sans paramètre
    public Tournee() {
        compteur++;
        this.id = compteur;
        this.date = LocalDate.now();
        this.statut = StatutTournee.EN_COURS;
        this.agent = null;
        this.quartier = "";
        this.conteneurs = new ArrayList<Conteneur>();
        this.collectes = new ArrayList<Collecte>();
    }

    //Constructeur paramétré : une nouvelle tournee est datee du jour et EN_COURS
    public Tournee(AgentCollecte agent, String quartier) {
        compteur++;
        this.id = compteur;
        this.date = LocalDate.now();
        this.statut = StatutTournee.EN_COURS;
        this.agent = agent;
        this.quartier = quartier;
        this.conteneurs = new ArrayList<Conteneur>();
        this.collectes = new ArrayList<Collecte>();
    }

    /**
      Ajoute un conteneur à la fin de la tournée (l'ordre d'ajout = l'ordre de passage)
     et crée l'objet Collecte correspondant (non validé).
     */
    public void ajouterConteneur(Conteneur c) {
        this.conteneurs.add(c);
        this.collectes.add(new Collecte(this, c));
    }

    // Vrai si la tournée est terminée.
    public boolean estTerminee() {
        //  equals u pour comparer deux dates (d1.equals(d2)).
        return this.statut.equals(StatutTournee.TERMINEE);
    }

    // Vrai si la tournée est en cours
    public boolean estEnCours() {
        return this.statut.equals(StatutTournee.EN_COURS);
    }

    //regle 7 : passe la tournée à TERMINEE
    public void terminer() {
        this.statut = StatutTournee.TERMINEE;
    }

    //6eme regle : vrai si ce conteneur figure dans la tournée.
    public boolean contientConteneur(Conteneur c) {
        for (Conteneur x : this.conteneurs) {
            if (x.getId() == c.getId()) {
                return true;
            }
        }
        return false;
    }

    // Retourne la Collecte associee à ce conteneur, ou null sil nest pas dans la tournée.
    public Collecte rechercherCollecte(Conteneur c) {
        for (Collecte col : this.collectes) {
            if (col.getConteneur().getId() == c.getId()) {
                return col;
            }
        }
        return null;
    }

    //regle 7: vrai si tous les conteneurs de la tournée sont valides
    public boolean tousValides() {
        for (Collecte col : this.collectes) {
            if (!col.isValidee()) {
                return false;
            }
        }
        return true;
    }

    //7eme regle  : liste des conteneurs non validés (à reporter dans la tournée suivante). */
    public ArrayList<Conteneur> getConteneursNonValides() {
        ArrayList<Conteneur> resultat = new ArrayList<Conteneur>();
        for (Collecte col : this.collectes) {
            if (!col.isValidee()) {
                resultat.add(col.getConteneur());
            }
        }
        return resultat;
    }

    //Getters / setters pas de set id
    public int getId() {
        return this.id;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStatut() {
        return this.statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public AgentCollecte getAgent() {
        return this.agent;
    }

    public void setAgent(AgentCollecte agent) {
        this.agent = agent;
    }

    public String getQuartier() {
        return this.quartier;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    public ArrayList<Conteneur> getConteneurs() {
        return this.conteneurs;
    }

    public ArrayList<Collecte> getCollectes() {
        return this.collectes;
    }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String nomAgent = "";
        if (this.agent != null) {
            nomAgent = this.agent.getNom();
        }
        return "Tournée N°" + this.id + " du " + this.date.format(f)
                + " | " + this.quartier + " | agent : " + nomAgent
                + " | " + this.conteneurs.size() + " conteneur(s) | " + this.statut;
    }
}


