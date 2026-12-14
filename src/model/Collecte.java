package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
  Collecte : classe d'association entre Tournee et Conteneur
  Une Collecte est créée quand le conteneur est ajouté à la tournée (validee = faux),
 puis mise à jour quand l'agent valide la collecte (regle 6).
 */
public class Collecte {

    // Attributs
    private double volume;            // en litres
    private LocalDate dateCollecte;   // null tant que la collecte n'est pas validée
    private boolean validee;

    // Ajout : une classe d'association relie deux objets ; en Java, ce sont deux attributs
    // dont le type est une classe (vu en cours : chapitre « Paradigme objet »)
    private Tournee tournee;
    private Conteneur conteneur;

    // Constructeur sans paramètre.
    public Collecte() {
        this.volume = 0;
        this.dateCollecte = null;
        this.validee = false;
        this.tournee = null;
        this.conteneur = null;
    }

    // Constructeur paramétré : collecte prévue, pas encore validée.
    public Collecte(Tournee tournee, Conteneur conteneur) {
        this.tournee = tournee;
        this.conteneur = conteneur;
        this.volume = 0;
        this.dateCollecte = null;
        this.validee = false;
    }

    //6eme regle : enregistre le volume collecté et la date, et marque la collecte comme validée
    public void valider(double volume, LocalDate dateCollecte) {
        this.volume = volume;
        this.dateCollecte = dateCollecte;
        this.validee = true;
    }

    // les getters & setters
    public double getVolume() {
        return this.volume;
    }

    public void setVolume(double volume) {
        this.volume = volume;
    }

    public LocalDate getDateCollecte() {
        return this.dateCollecte;
    }

    public void setDateCollecte(LocalDate dateCollecte) {
        this.dateCollecte = dateCollecte;
    }

    public boolean isValidee() {
        return this.validee;
    }

    public void setValidee(boolean validee) {
        this.validee = validee;
    }

    public Tournee getTournee() {
        return this.tournee;
    }

    public void setTournee(Tournee tournee) {
        this.tournee = tournee;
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
        String texte = "Conteneur N°" + this.conteneur.getId() + " " + this.conteneur.getType()
                + " | " + this.conteneur.getAdresse() + " | ";
        if (this.validee) {
            texte = texte + "VALIDÉE le " + this.dateCollecte.format(f) + " : " + this.volume + " L collectés";
        } else {
            texte = texte + "à collecter (taux " + this.conteneur.getTauxRemplissage()
                    + " %, priorité " + this.conteneur.getPrioriteArrondie() + ")";
        }
        return texte;
    }
}


