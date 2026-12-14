package model;

import java.time.LocalDate;

//Conteneur verre (recyclable). Le verre est lourd : la limite de poids est atteinte avant le plein, d'où un coefficient plus élevé.

// héritage avec extends
public class Verre extends Conteneur {

    // RG3 : coefficient du verre (vu en cours : constante static final)
    public static final double COEFFICIENT_VERRE = 1.5;

    //Constructeur sans paramètre. */
    public Verre() {
        super();
    }

    //Constructeur paramétré
    public Verre(String adresse, String quartier, double capacite, double tauxRemplissage,
                 LocalDate dateDerniereCollecte) {
        super(adresse, quartier, capacite, tauxRemplissage, dateDerniereCollecte);
    }

    /**
      RG3 : P = 1,5 × T + 5 × S
     T = taux de remplissage, S = signalements actifs.
     RG4 : plafond à 100.
     */
    // redéfinition d'une méthode abstraite + @Override
    @Override
    public double calculerPriorite() {
        double t = getTauxRemplissage();
        int s = nbSignalementsActifs();
        double p = COEFFICIENT_VERRE * t + POINTS_PAR_SIGNALEMENT * s;
        return plafonner(p);
    }

    @Override
    public String getType() {
        return TYPE_VERRE;
    }

    // BF5 : fiche de tri
    @Override
    public String getDechetsAcceptes() {
        return "Bouteilles en verre, bocaux et pots en verre (sans couvercle), flacons de parfum en verre. À NE PAS METTRE : vaisselle, porcelaine, miroirs, ampoules, vitres.";
    }
}

