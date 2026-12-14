package model;
import model.Conteneur;

import java.time.LocalDate;

/**Conteneur organique. Les déchets organiques se dégradent : la priorité augmente avec le nombre de jours depuis la dernière collecte.*/
// héritage avec extends
public class Organique extends Conteneur {

    // troisieme regle: chaque jour depuis la dernière collecte augmente le taux de 10 %
    public static final double COEFFICIENT_JOUR = 0.1;

    // Constructeur sans paramètre
    public Organique() {

        super();
    }

    //Constructeur paramétré.
    public Organique(String adresse, String quartier, double capacite, double tauxRemplissage,
                     LocalDate dateDerniereCollecte) {
        super(adresse, quartier, capacite, tauxRemplissage, dateDerniereCollecte);
    }

    /**
     RG3 : P = T × (1 + 0,1 × J) + 5 × S
      T = taux de remplissage, S = signalements actifs, J = jours depuis la dernière collecte (J = 0 juste après une collecte).
      RG4 : plafond à 100.
     */
    //  redéfinition d'une méthode abstraite +
    @Override
    public double calculerPriorite() {
        double t = getTauxRemplissage();
        int s = nbSignalementsActifs();
        int j = joursDepuisCollecte();
        double p = t * (1 + COEFFICIENT_JOUR * j) + POINTS_PAR_SIGNALEMENT * s;
        return plafonner(p);
    }

    @Override
    public String getType() {
        return TYPE_ORGANIQUE;
    }

    // BF5 : fiche de tri
    @Override
    public String getDechetsAcceptes() {
        return "Épluchures de fruits et légumes, restes de repas, marc de café, sachets de thé, coquilles d'œufs, pain rassis, déchets de jardin (feuilles, herbe). À NE PAS METTRE : plastique, verre, métal.";
    }
}


