package model;

import java.time.LocalDate;

/**
  Conteneur plastique (recyclable). Priorité selon le taux et les signalements.*/
// héritage avec extends
public class Plastique extends Conteneur {

    // Constructeur sans paramètre
    public Plastique() {
        super();
    }

    // Constructeur paramétré
    public Plastique(String adresse, String quartier, double capacite, double tauxRemplissage,
                     LocalDate dateDerniereCollecte) {
        super(adresse, quartier, capacite, tauxRemplissage, dateDerniereCollecte);
    }

    /**
      RG3 : P = T + 5 × S
     T = taux de remplissage, S = signalements actifs.
     RG4 : plafond à 100.
     */
    // redéfinition d'une méthode abstraite + @Override
    @Override
    public double calculerPriorite() {
        double t = getTauxRemplissage();
        int s = nbSignalementsActifs();
        double p = t + POINTS_PAR_SIGNALEMENT * s;
        return plafonner(p);
    }

    @Override
    public String getType() {
        return TYPE_PLASTIQUE;
    }

    /** BF5 : fiche de tri. */
    @Override
    public String getDechetsAcceptes() {
        return "Bouteilles et flacons en plastique, bouteilles d'eau et de soda, emballages en plastique, sacs plastiques, pots de yaourt, barquettes, canettes et boîtes de conserve. À NE PAS METTRE : verre, restes alimentaires.";
    }
}

