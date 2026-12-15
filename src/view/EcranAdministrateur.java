package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Conteneur;
import model.Utilisateur;
import service.IGestionConteneur;


public class EcranAdministrateur implements EventHandler<ActionEvent> {

    private EcoCollecteApp app;
    private Utilisateur administrateur;
    private IGestionConteneur gestionConteneur;

    // Liste et filtres
    private ComboBox<String> comboQuartier;
    private ComboBox<String> comboType;
    private ListView<Conteneur> listeConteneurs;

    // Formulaire
    private ComboBox<String> comboTypeFormulaire;
    private TextField champAdresse;
    private TextField champQuartier;
    private TextField champCapacite;
    private TextField champTaux;
    private TextField champDate;
    private Label lblSelection;
    private Label lblMessage;

    private Button btnAjouter;
    private Button btnCharger;
    private Button btnModifier;
    private Button btnSupprimer;
    private Button btnVider;
    private Button btnDeconnexion;

    // Identifiant du conteneur chargé dans le formulaire (-1 = aucun)
    private int idSelectionne;

    public EcranAdministrateur(EcoCollecteApp app, Utilisateur administrateur) {
        this.app = app;
        this.administrateur = administrateur;
        this.gestionConteneur = app.getGestionConteneur();
        this.idSelectionne = -1;
    }

    public BorderPane creerContenu() {
        this.btnDeconnexion = new Button("Se déconnecter");
        this.btnDeconnexion.setOnAction(this);

        TabPane onglets = new TabPane();
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        onglets.getTabs().add(new Tab("Gestion des conteneurs", creerOngletGestion()));
        PanneauStatistiques stats = new PanneauStatistiques(this.app.getGestionStatistiques());
        onglets.getTabs().add(new Tab("Statistiques", stats.creerContenu()));

        BorderPane racine = new BorderPane();
        racine.setTop(this.app.creerBandeau("Espace administrateur", this.administrateur, this.btnDeconnexion));
        racine.setCenter(onglets);
        racine.setStyle("-fx-background-color: " + Apparence.FOND_APPLICATION + ";");
        return racine;
    }


    private HBox creerOngletGestion() {
        // ----- Partie gauche : filtres + liste -----
        this.comboQuartier = new ComboBox<String>();
        Apparence.remplirQuartiers(this.comboQuartier, this.gestionConteneur, true);
        this.comboType = new ComboBox<String>();
        Apparence.remplirTypes(this.comboType, true);
        this.comboQuartier.setOnAction(this);
        this.comboType.setOnAction(this);
        HBox filtres = new HBox(10, new Label("Quartier :"), this.comboQuartier, new Label("Type :"), this.comboType);
        filtres.setAlignment(Pos.CENTER_LEFT);

        this.listeConteneurs = new ListView<Conteneur>();
        this.listeConteneurs.setCellFactory(new FabriqueCelluleConteneur());
        VBox.setVgrow(this.listeConteneurs, Priority.ALWAYS);

        VBox gauche = new VBox(10, filtres, this.listeConteneurs);
        HBox.setHgrow(gauche, Priority.ALWAYS);

        // Partie droite : formulaire 
        VBox droite = creerFormulaire();

        filtrer();
        HBox onglet = new HBox(14, gauche, droite);
        onglet.setPadding(new Insets(14));
        return onglet;
    }

    private VBox creerFormulaire() {
        Label titre = new Label("Conteneur");
        titre.setStyle(Apparence.STYLE_TITRE);

        this.comboTypeFormulaire = new ComboBox<String>();
        Apparence.remplirTypes(this.comboTypeFormulaire, false);
        this.champAdresse = new TextField();
        this.champQuartier = new TextField();
        this.champQuartier.setPromptText("ex. Korba");
        this.champCapacite = new TextField();
        this.champCapacite.setPromptText("en litres, > 0");
        this.champTaux = new TextField();
        this.champTaux.setPromptText("0 à 100");
        this.champDate = new TextField();
        this.champDate.setPromptText("jj/mm/aaaa (vide = aujourd'hui)");

        GridPane grille = new GridPane();
        grille.setHgap(8);
        grille.setVgap(8);
        grille.add(new Label("Type * :"), 0, 0);
        grille.add(this.comboTypeFormulaire, 1, 0);
        grille.add(new Label("Adresse * :"), 0, 1);
        grille.add(this.champAdresse, 1, 1);
        grille.add(new Label("Quartier * :"), 0, 2);
        grille.add(this.champQuartier, 1, 2);
        grille.add(new Label("Capacité (L) * :"), 0, 3);
        grille.add(this.champCapacite, 1, 3);
        grille.add(new Label("Taux (%) * :"), 0, 4);
        grille.add(this.champTaux, 1, 4);
        grille.add(new Label("Dernière collecte :"), 0, 5);
        grille.add(this.champDate, 1, 5);

        this.btnAjouter = new Button("Ajouter");
        this.btnAjouter.setStyle(Apparence.STYLE_BOUTON_PRINCIPAL);
        this.btnCharger = new Button("Charger la sélection");
        this.btnModifier = new Button("Enregistrer la modification");
        this.btnSupprimer = new Button("Supprimer la sélection");
        this.btnSupprimer.setStyle("-fx-text-fill: " + Apparence.ROUGE_ERREUR + "; -fx-font-weight: bold;");
        this.btnVider = new Button("Vider le formulaire");
        this.btnAjouter.setOnAction(this);
        this.btnCharger.setOnAction(this);
        this.btnModifier.setOnAction(this);
        this.btnSupprimer.setOnAction(this);
        this.btnVider.setOnAction(this);
        this.btnAjouter.setMaxWidth(Double.MAX_VALUE);
        this.btnCharger.setMaxWidth(Double.MAX_VALUE);
        this.btnModifier.setMaxWidth(Double.MAX_VALUE);
        this.btnSupprimer.setMaxWidth(Double.MAX_VALUE);
        this.btnVider.setMaxWidth(Double.MAX_VALUE);

        this.lblSelection = new Label("Nouveau conteneur (aucune sélection chargée)");
        this.lblSelection.setWrapText(true);
        Label aide = new Label("* champ obligatoire. Le type d'un conteneur existant ne peut pas être modifié : "
                + "supprimez-le puis recréez-le.");
        aide.setWrapText(true);
        aide.setStyle("-fx-text-fill: #5A5A5A; -fx-font-size: 11px;");
        this.lblMessage = new Label("");
        this.lblMessage.setWrapText(true);

        VBox formulaire = new VBox(10, titre, this.lblSelection, grille, this.btnAjouter, this.btnCharger,
                this.btnModifier, this.btnSupprimer, this.btnVider, aide, this.lblMessage);
        formulaire.setPadding(new Insets(14));
        formulaire.setPrefWidth(360);
        formulaire.setMinWidth(340);
        formulaire.setStyle(Apparence.STYLE_PANNEAU);
        return formulaire;
    }

    private void filtrer() {
        Apparence.remplirListe(this.listeConteneurs,
                this.gestionConteneur.consulterConteneurs(this.comboQuartier.getValue(), this.comboType.getValue()));
    }

    private void rafraichir() {
        String quartierChoisi = this.comboQuartier.getValue();
        Apparence.remplirQuartiers(this.comboQuartier, this.gestionConteneur, true);
        if (this.comboQuartier.getItems().contains(quartierChoisi)) {
            this.comboQuartier.setValue(quartierChoisi);
        }
        filtrer();
    }


    private void ajouter() {
        String texteDate = this.champDate.getText();
        LocalDate date = this.gestionConteneur.lireDate(texteDate);
        
        if (texteDate.trim().length() > 0 && date == null) {
            Apparence.afficherErreur(this.lblMessage, "Date de dernière collecte invalide : utilisez le format jj/mm/aaaa.");
            return;
        }
        boolean ok = this.gestionConteneur.ajouterConteneur(this.comboTypeFormulaire.getValue(),
                this.champAdresse.getText(), this.champQuartier.getText(),
                this.gestionConteneur.lireNombre(this.champCapacite.getText()),
                this.gestionConteneur.lireNombre(this.champTaux.getText()), date);
        Apparence.afficherResultat(this.lblMessage, ok, this.gestionConteneur.getMessage());
        if (ok) {
            viderFormulaire();
            rafraichir();
        }
    }

    private void chargerSelection() {
        Conteneur c = this.listeConteneurs.getSelectionModel().getSelectedItem();
        if (c == null) {
            Apparence.afficherErreur(this.lblMessage, "Veuillez d'abord sélectionner un conteneur dans la liste.");
            return;
        }
        this.idSelectionne = c.getId();
        this.comboTypeFormulaire.setValue(c.getType());
        this.champAdresse.setText(c.getAdresse());
        this.champQuartier.setText(c.getQuartier());
        // Vu en cours : concaténation "" + nombre pour obtenir un String
        this.champCapacite.setText("" + c.getCapacite());
        this.champTaux.setText("" + c.getTauxRemplissage());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        this.champDate.setText(c.getDateDerniereCollecte().format(f));
        this.lblSelection.setText("Conteneur N°" + c.getId() + " (" + c.getType() + ") chargé : modifiez puis enregistrez.");
        this.lblMessage.setText("");
    }

    private void modifier() {
        if (this.idSelectionne == -1) {
            Apparence.afficherErreur(this.lblMessage, "Cliquez d'abord sur « Charger la sélection ».");
            return;
        }
        boolean ok = this.gestionConteneur.modifierConteneur(this.idSelectionne, this.champAdresse.getText(),
                this.champQuartier.getText(), this.gestionConteneur.lireNombre(this.champCapacite.getText()),
                this.gestionConteneur.lireNombre(this.champTaux.getText()));
        Apparence.afficherResultat(this.lblMessage, ok, this.gestionConteneur.getMessage());
        if (ok) {
            rafraichir();
        }
    }

    private void supprimer() {
        Conteneur c = this.listeConteneurs.getSelectionModel().getSelectedItem();
        if (c == null) {
            Apparence.afficherErreur(this.lblMessage, "Veuillez d'abord sélectionner un conteneur dans la liste.");
            return;
        }
        boolean ok = this.gestionConteneur.supprimerConteneur(c.getId());
        Apparence.afficherResultat(this.lblMessage, ok, this.gestionConteneur.getMessage());
        if (ok) {
            if (c.getId() == this.idSelectionne) {
                viderFormulaire();
            }
            rafraichir();
        }
    }

    private void viderFormulaire() {
        this.idSelectionne = -1;
        this.champAdresse.clear();
        this.champQuartier.clear();
        this.champCapacite.clear();
        this.champTaux.clear();
        this.champDate.clear();
        this.comboTypeFormulaire.getSelectionModel().select(0);
        this.lblSelection.setText("Nouveau conteneur (aucune sélection chargée)");
    }

    @Override
    public void handle(ActionEvent evenement) {
        Object source = evenement.getSource();
        if (source == this.comboQuartier || source == this.comboType) {
            filtrer();
        } else if (source == this.btnAjouter) {
            ajouter();
        } else if (source == this.btnCharger) {
            chargerSelection();
        } else if (source == this.btnModifier) {
            modifier();
        } else if (source == this.btnSupprimer) {
            supprimer();
        } else if (source == this.btnVider) {
            viderFormulaire();
            this.lblMessage.setText("");
        } else if (source == this.btnDeconnexion) {
            this.app.deconnecter(this.administrateur);
        }
    }
}
