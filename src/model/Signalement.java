package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Signalement d'un conteneur plein, créé par un citoyen, à une date,
 * avec un commentaire facultatif, pour un seul conteneur.
 */
public class Signalement {


    private static int compteur = 0;

    // Attributs
    private int id;
    private LocalDate date;
    private String commentaire;   // facultatif
    private boolean actif;        // RG1

    // Ajout : les deux associations du diagramme (Citoyen 1 — 0..* Signalement,
    // Signalement 0..* — 1 Conteneur) deviennent des attributs dont le type est une classe.
    //  attribut de type « défini par une classe » (chapitre « Paradigme objet »)
    private Citoyen citoyen;
    private Conteneur conteneur;

    //Constructeur sans paramètre.
    public Signalement() {
        compteur++;
        this.id = compteur;
        this.date = LocalDate.now();
        this.commentaire = "";
        this.actif = true;
        this.citoyen = null;
        this.conteneur = null;
    }

    /**
      Constructeur utilisé dans le diagramme de séquence :
      new Signalement(citoyen, conteneur, commentaire).
     Le signalement est daté du jour et il est actif (RG1).
     */
    public Signalement(Citoyen citoyen, Conteneur conteneur, String commentaire) {
        compteur++;
        this.id = compteur;
        this.date = LocalDate.now();
        this.citoyen = citoyen;
        this.conteneur = conteneur;
        this.actif = true;
        // Le commentaire est facultatif : on évite de garder null
        if (commentaire == null) {
            this.commentaire = "";
        } else {
            this.commentaire = commentaire;
        }
    }

    /** RG1 : la validation de la collecte désactive le signalement. */
    public void desactiver() {
        this.actif = false;
    }

    //  Getters / setters (pas de setId)
    public int getId() {
        return this.id;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCommentaire() {
        return this.commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public boolean isActif() {
        return this.actif;
    }

    public Citoyen getCitoyen() {
        return this.citoyen;
    }

    public void setCitoyen(Citoyen citoyen) {
        this.citoyen = citoyen;
    }

    public Conteneur getConteneur() {
        return this.conteneur;
    }

    public void setConteneur(Conteneur conteneur) {
        this.conteneur = conteneur;
    }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String etat;
        if (this.actif) {
            etat = "actif";
        } else {
            etat = "inactif";
        }
        String texte = "Signalement N°" + this.id + " du " + this.date.format(f) + " (" + etat + ")";
        if (this.citoyen != null) {
            texte = texte + " par " + this.citoyen.getNom();
        }
        if (this.conteneur != null) {
            texte = texte + " sur le conteneur N°" + this.conteneur.getId();
        }
        if (this.commentaire.length() > 0) {
            texte = texte + " : « " + this.commentaire + " »";
        }
        return texte;
    }
}


