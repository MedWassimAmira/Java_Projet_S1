package service;

import java.util.ArrayList;

/**
 * Contrat du gestionnaire des statistiques (BF10 : volumes par type de déchet).
 */
public interface IGestionStatistiques {

    // Diagramme de classes : volume total collecté (en litres) pour un type de déchet
    double calculerVolumeCollecte(String type);

    // Diagramme de classes : nombre de conteneurs collectés (collectes validées)
    int calculerNombreConteneursCollectes();

    // Ajout : nombre de collectes validées pour un type
    int calculerNombreCollectes(String type);

    // Ajout : volume total, tous types confondus
    double calculerVolumeTotal();

    // Diagramme de classes : genererStatistiques() : Map.
    // La Map n'a pas été vue en cours : comme convenu, on retourne une ArrayList<String>
    // (une ligne de texte par type de déchet + une ligne de total).
    ArrayList<String> genererStatistiques();
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) : aucune.
 * Pour l'oral, la version du diagramme serait :
 * NOUVEAU (hors cours) : Map / HashMap
 * Explication : une Map associe une CLÉ à une VALEUR, par exemple
 *   map.put("Verre", 1250.0) puis map.get("Verre"). Ici la clé serait le type de déchet
 *   et la valeur le volume collecté.
 * À rechercher : "java HashMap put get", "différence List et Map java"
 * ===================================================================== */
