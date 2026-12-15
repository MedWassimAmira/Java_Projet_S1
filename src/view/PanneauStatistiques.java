package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Conteneur;
import service.IGestionStatistiques;

/**
 * Onglet « Statistiques » (BF10), partagé par l'agent et l'administrateur :
 * volume collecté et nombre de collectes par type de déchet, avec une barre proportionnelle
 * de la couleur du type.
 */
// NOUVEAU (hors cours) : EventHandler<ActionEvent> (voir EcranConnexion)
public class PanneauStatistiques implements EventHandler<ActionEvent> {

    // Largeur maximale d'une barre, en pixels
    private static final double LARGEUR_BARRE = 420;

    private IGestionStatistiques gestionStatistiques;
    private VBox lignes;
    private Button btnActualiser;

    public PanneauStatistiques(IGestionStatistiques gestionStatistiques) {
        this.gestionStatistiques = gestionStatistiques;
    }

    public VBox creerContenu() {
        Label titre = new Label("Volumes collectés par type de déchet (collectes validées)");
        titre.setStyle(Apparence.STYLE_TITRE);
        this.btnActualiser = new Button("Actualiser");
        this.btnActualiser.setOnAction(this);
        this.lignes = new VBox(12);
        actualiser();
        VBox contenu = new VBox(14, titre, this.btnActualiser, this.lignes);
        contenu.setPadding(new Insets(18));
        return contenu;
    }

    /** Reconstruit les lignes à partir des chiffres du gestionnaire. */
    private void actualiser() {
        // NOUVEAU (hors cours) : getChildren().clear() / add()
        // Explication : getChildren() est la liste des composants d'une VBox ; on la vide puis
        //   on la remplit, comme une ArrayList.
        // À rechercher : "javafx Pane getChildren"
        this.lignes.getChildren().clear();
        String[] types = {Conteneur.TYPE_PLASTIQUE, Conteneur.TYPE_VERRE, Conteneur.TYPE_ORGANIQUE};

        // Le plus grand volume sert de référence pour la longueur des barres
        double max = 0;
        for (int i = 0; i < types.length; i++) {
            double v = this.gestionStatistiques.calculerVolumeCollecte(types[i]);
            if (v > max) {
                max = v;
            }
        }
        for (int i = 0; i < types.length; i++) {
            this.lignes.getChildren().add(creerLigne(types[i], max));
        }

        // Ligne de total : on réutilise la dernière ligne de genererStatistiques()
        int dernier = this.gestionStatistiques.genererStatistiques().size() - 1;
        Label total = new Label(this.gestionStatistiques.genererStatistiques().get(dernier));
        total.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        this.lignes.getChildren().add(total);
    }

    private HBox creerLigne(String type, double max) {
        double volume = this.gestionStatistiques.calculerVolumeCollecte(type);
        int nb = this.gestionStatistiques.calculerNombreCollectes(type);

        Label nom = new Label(type);
        nom.setMinWidth(100);
        nom.setStyle(Apparence.styleBadge(type));

        // Barre : une Region vide dont la largeur est proportionnelle au volume
        Region barre = new Region();
        double largeur = 2;
        if (max > 0) {
            largeur = Math.max(2, LARGEUR_BARRE * volume / max);
        }
        barre.setPrefSize(largeur, 22);
        barre.setMinWidth(largeur);
        barre.setStyle("-fx-background-color: " + Apparence.couleurForte(type) + "; -fx-background-radius: 3;");

        Label chiffres = new Label(volume + " L, " + nb + " collecte(s)");
        HBox ligne = new HBox(12, nom, barre, chiffres);
        ligne.setAlignment(Pos.CENTER_LEFT);
        return ligne;
    }

    @Override
    public void handle(ActionEvent evenement) {
        if (evenement.getSource() == this.btnActualiser) {
            actualiser();
        }
    }
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier :
 *  1. getChildren().clear()/add() pour reconstruire un affichage.
 *  2. Region utilisée comme barre colorée (setPrefSize, setStyle).
 *  3. Math.max (même famille que Math.ceil vu au TD 3) : barre d'au moins 2 pixels.
 * ===================================================================== */
