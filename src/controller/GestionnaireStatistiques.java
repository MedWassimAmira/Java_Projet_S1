package controller;

import java.util.ArrayList;

import model.Collecte;
import model.Conteneur;
import service.IGestionStatistiques;
import service.IGestionTournee;

/**
 Statistiques de collecte par type de déchet (besoin fonctionnekl 10), calculées à partir des collectes
  validées des tournées (analyse).
 */
public class GestionnaireStatistiques implements IGestionStatistiques {

    // Vu en cours : tableau à une dimension initialisé avec ses valeurs (chapitre 1)
    private static final String[] TYPES = {Conteneur.TYPE_PLASTIQUE, Conteneur.TYPE_VERRE, Conteneur.TYPE_ORGANIQUE};

    private IGestionTournee gestionTournee;

    public GestionnaireStatistiques(IGestionTournee gestionTournee) {
        this.gestionTournee = gestionTournee;
    }

    @Override
    public double calculerVolumeCollecte(String type) {
        double total = 0;
        for (Collecte col : this.gestionTournee.getCollectesValidees()) {
            // getType() : polymorphisme, pas d'instanceof
            if (col.getConteneur().getType().equals(type)) {
                total = total + col.getVolume();
            }
        }
        return total;
    }

    @Override
    public int calculerNombreConteneursCollectes() {
        return this.gestionTournee.getCollectesValidees().size();
    }

    @Override
    public int calculerNombreCollectes(String type) {
        int nb = 0;
        for (Collecte col : this.gestionTournee.getCollectesValidees()) {
            if (col.getConteneur().getType().equals(type)) {
                nb++;
            }
        }
        return nb;
    }

    @Override
    public double calculerVolumeTotal() {
        double total = 0;
        for (int i = 0; i < TYPES.length; i++) {
            total = total + calculerVolumeCollecte(TYPES[i]);
        }
        return total;
    }

    @Override
    public ArrayList<String> genererStatistiques() {
        ArrayList<String> lignes = new ArrayList<String>();
        for (int i = 0; i < TYPES.length; i++) {
            lignes.add(TYPES[i] + " : " + calculerNombreCollectes(TYPES[i]) + " collecte(s), "
                    + arrondir(calculerVolumeCollecte(TYPES[i])) + " L");
        }
        lignes.add("TOTAL : " + calculerNombreConteneursCollectes() + " collecte(s), "
                + arrondir(calculerVolumeTotal()) + " L");
        return lignes;
    }

    // Arrondi à 1 décimale pour l'affichage (voir Conteneur.getPrioriteArrondie)
    public double arrondir(double valeur) {
        //  Math.round, comme Conteneur.java
        return Math.round(valeur * 10) / 10.0;
    }
}


