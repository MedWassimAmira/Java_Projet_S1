package view;

import java.util.ArrayList;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import model.Conteneur;
import service.IGestionConteneur;

/**
 * Charte graphique (une couleur par type de déchet) et petites méthodes d'affichage
 * réutilisées par tous les écrans. Aucune règle de gestion ici : uniquement de la présentation.
 *
 * Charte :
 *   Plastique = jaune (couleur habituelle des bacs à emballages)
 *   Verre     = vert
 *   Organique = brun (terre, compost)
 */
public class Apparence {

    // Vu en cours : constantes static final
    public static final String VERT_FONCE = "#1F4D3A";
    public static final String FOND_APPLICATION = "#F4F3EE";
    public static final String ROUGE_ERREUR = "#B3261E";
    public static final String VERT_SUCCES = "#1E6B3A";

    // Couleurs par type : couleur forte (bordure, badge) et couleur claire (fond)
    public static final String PLASTIQUE_FORT = "#C99A06";
    public static final String PLASTIQUE_CLAIR = "#FFF3C4";
    public static final String VERRE_FORT = "#2E7D32";
    public static final String VERRE_CLAIR = "#DCEFD9";
    public static final String ORGANIQUE_FORT = "#7B4B2A";
    public static final String ORGANIQUE_CLAIR = "#EFE0D1";


    public static final String STYLE_TITRE_BANDEAU = "-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;";
    public static final String STYLE_TITRE = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + VERT_FONCE + ";";
    public static final String STYLE_BOUTON_PRINCIPAL = "-fx-background-color: " + VERT_FONCE
            + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14 6 14;";
    public static final String STYLE_PANNEAU = "-fx-background-color: white; -fx-border-color: #D9D6CC; -fx-border-radius: 6; -fx-background-radius: 6;";

    /** Couleur forte d'un type de déchet. */
    public static String couleurForte(String type) {
        // Vu en cours : switch (ici sur un String, possible depuis Java 7)
        switch (type) {
            case Conteneur.TYPE_PLASTIQUE:
                return PLASTIQUE_FORT;
            case Conteneur.TYPE_VERRE:
                return VERRE_FORT;
            case Conteneur.TYPE_ORGANIQUE:
                return ORGANIQUE_FORT;
            default:
                return "#666666";
        }
    }

    /** Couleur claire (fond) d'un type de déchet. */
    public static String couleurClaire(String type) {
        switch (type) {
            case Conteneur.TYPE_PLASTIQUE:
                return PLASTIQUE_CLAIR;
            case Conteneur.TYPE_VERRE:
                return VERRE_CLAIR;
            case Conteneur.TYPE_ORGANIQUE:
                return ORGANIQUE_CLAIR;
            default:
                return "#FFFFFF";
        }
    }


    public static String styleBadge(String type) {
        return "-fx-background-color: " + couleurClaire(type) + "; -fx-text-fill: " + couleurForte(type)
                + "; -fx-border-color: " + couleurForte(type) + "; -fx-font-weight: bold;"
                + " -fx-padding: 2 8 2 8; -fx-background-radius: 10; -fx-border-radius: 10;";
    }


    public static String styleLigne(String type) {
        return "-fx-border-color: transparent transparent transparent " + couleurForte(type)
                + "; -fx-border-width: 0 0 0 6; -fx-padding: 6 6 6 8;";
    }

    //Affiche un message d'erreur en rouge (exigence : messages d'erreur explicites)
    public static void afficherErreur(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: " + ROUGE_ERREUR + "; -fx-font-weight: bold;");
    }

    //Affiche une confirmation en vert
    public static void afficherSucces(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: " + VERT_SUCCES + "; -fx-font-weight: bold;");
    }

    //Affiche le message d'un gestionnaire, en vert si l'action a réussi, en rouge sinon.
    public static void afficherResultat(Label label, boolean reussi, String message) {
        if (reussi) {
            afficherSucces(label, message);
        } else {
            afficherErreur(label, message);
        }
    }

    //Remplit une liste déroulante avec les quartiers (et « Tous » si demandé)
    public static void remplirQuartiers(ComboBox<String> combo, IGestionConteneur gc, boolean avecTous) {
        combo.getItems().clear();
        if (avecTous) {
            combo.getItems().add(Conteneur.TOUS);
        }
        for (String q : gc.getQuartiers()) {
            combo.getItems().add(q);
        }
        if (combo.getItems().size() > 0) {
            //  getSelectionModel().select(indice) — voir EcranCitoyen
            combo.getSelectionModel().select(0);
        }
    }

    //Remplit une liste déroulante avec les types (et « Tous » si demandé)
    public static void remplirTypes(ComboBox<String> combo, boolean avecTous) {
        combo.getItems().clear();
        if (avecTous) {
            combo.getItems().add(Conteneur.TOUS);
        }
        combo.getItems().add(Conteneur.TYPE_PLASTIQUE);
        combo.getItems().add(Conteneur.TYPE_VERRE);
        combo.getItems().add(Conteneur.TYPE_ORGANIQUE);
        combo.getSelectionModel().select(0);
    }

    /** Copie une ArrayList de conteneurs dans une ListView. */
    public static void remplirListe(ListView<Conteneur> liste, ArrayList<Conteneur> conteneurs) {
        // getItems() renvoie la liste affichée : on s'en sert comme d'une ArrayList (clear, add)
        liste.getItems().clear();
        for (Conteneur c : conteneurs) {
            liste.getItems().add(c);
        }
    }
}


