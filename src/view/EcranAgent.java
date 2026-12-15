package view;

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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.AgentCollecte;
import model.Collecte;
import model.Conteneur;
import model.Tournee;
import service.IGestionConteneur;
import service.IGestionTournee;

public class EcranAgent implements EventHandler<ActionEvent> {

    private EcoCollecteApp app;
    private AgentCollecte agent;
    private IGestionConteneur gestionConteneur;
    private IGestionTournee gestionTournee;

    private Tournee tourneeAffichee;

    // Onglet conteneurs
    private ComboBox<String> comboQuartier;
    private ComboBox<String> comboType;
    private ListView<Conteneur> listeConteneurs;
    private TextField champTaux;
    private Button btnFiltrer;
    private Button btnMettreAJourTaux;
    private Label lblMessageConteneurs;

    // Onglet tournée
    private ComboBox<String> comboQuartierTournee;
    private ListView<Collecte> listeTournee;
    private Label lblInfoTournee;
    private Label lblMessageTournee;
    private Button btnGenerer;
    private Button btnValider;
    private Button btnCloturer;

    private ListView<String> listeNotifications;
    private Button btnActualiserNotifications;

    private Button btnDeconnexion;

    public EcranAgent(EcoCollecteApp app, AgentCollecte agent) {
        this.app = app;
        this.agent = agent;
        this.gestionConteneur = app.getGestionConteneur();
        this.gestionTournee = app.getGestionTournee();
        this.tourneeAffichee = this.gestionTournee.getTourneeEnCours(agent);
    }

    public BorderPane creerContenu() {
        this.btnDeconnexion = new Button("Se déconnecter");
        this.btnDeconnexion.setOnAction(this);

        // NOUVEAU (hors cours) : TabPane / Tab (voir EcranCitoyen)
        TabPane onglets = new TabPane();
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        onglets.getTabs().add(new Tab("Ma tournée", creerOngletTournee()));
        onglets.getTabs().add(new Tab("Conteneurs et taux", creerOngletConteneurs()));
        PanneauStatistiques stats = new PanneauStatistiques(this.app.getGestionStatistiques());
        onglets.getTabs().add(new Tab("Statistiques", stats.creerContenu()));
        onglets.getTabs().add(new Tab("Notifications", creerOngletNotifications()));

        BorderPane racine = new BorderPane();
        racine.setTop(this.app.creerBandeau("Espace agent de collecte", this.agent, this.btnDeconnexion));
        racine.setCenter(onglets);
        racine.setStyle("-fx-background-color: " + Apparence.FOND_APPLICATION + ";");
        return racine;
    }

    private VBox creerOngletTournee() {
        this.comboQuartierTournee = new ComboBox<String>();
        Apparence.remplirQuartiers(this.comboQuartierTournee, this.gestionConteneur, false);
        this.btnGenerer = new Button("Générer la tournée");
        this.btnGenerer.setStyle(Apparence.STYLE_BOUTON_PRINCIPAL);
        this.btnGenerer.setOnAction(this);
        HBox generation = new HBox(10, new Label("Quartier (secteur) :"), this.comboQuartierTournee, this.btnGenerer);
        generation.setAlignment(Pos.CENTER_LEFT);

        this.lblInfoTournee = new Label("");
        this.lblInfoTournee.setStyle(Apparence.STYLE_TITRE);

        this.listeTournee = new ListView<Collecte>();
        this.listeTournee.setCellFactory(new FabriqueCelluleCollecte());
        VBox.setVgrow(this.listeTournee, Priority.ALWAYS);

        this.btnValider = new Button("Valider la collecte du conteneur sélectionné");
        this.btnValider.setStyle(Apparence.STYLE_BOUTON_PRINCIPAL);
        this.btnValider.setOnAction(this);
        this.btnCloturer = new Button("Clôturer la tournée");
        this.btnCloturer.setOnAction(this);
        HBox actions = new HBox(10, this.btnValider, this.btnCloturer);

        this.lblMessageTournee = new Label("L'ordre de la liste est l'ordre de passage : priorité décroissante "
                + "(à égalité, le moins récemment collecté d'abord).");
        this.lblMessageTournee.setWrapText(true);

        afficherTournee();
        VBox onglet = new VBox(10, generation, this.lblInfoTournee, this.listeTournee, actions, this.lblMessageTournee);
        onglet.setPadding(new Insets(14));
        return onglet;
    }

    private void afficherTournee() {
        this.listeTournee.getItems().clear();
        if (this.tourneeAffichee == null) {
            this.lblInfoTournee.setText("Aucune tournée en cours. Choisissez un quartier puis générez une tournée.");
            return;
        }
        this.lblInfoTournee.setText(this.tourneeAffichee.toString());
        for (Collecte col : this.tourneeAffichee.getCollectes()) {
            this.listeTournee.getItems().add(col);
        }
    }

    private void genererTournee() {
        Tournee t = this.gestionTournee.genererTournee(this.agent, this.comboQuartierTournee.getValue());
        Apparence.afficherResultat(this.lblMessageTournee, t != null, this.gestionTournee.getMessage());
        if (t != null) {
            this.tourneeAffichee = t;
            afficherTournee();
        }
    }

    private void validerCollecte() {
        Collecte choisie = this.listeTournee.getSelectionModel().getSelectedItem();
        if (choisie == null) {
            Apparence.afficherErreur(this.lblMessageTournee, "Veuillez d'abord sélectionner un conteneur de la tournée.");
            return;
        }
        boolean ok = this.gestionTournee.validerCollecte(this.tourneeAffichee, choisie.getConteneur());
        Apparence.afficherResultat(this.lblMessageTournee, ok, this.gestionTournee.getMessage());
        afficherTournee();
        filtrer();
    }

    private void cloturerTournee() {
        boolean ok = this.gestionTournee.cloturerTournee(this.tourneeAffichee);
        Apparence.afficherResultat(this.lblMessageTournee, ok, this.gestionTournee.getMessage());
        afficherTournee();
    }


    private VBox creerOngletConteneurs() {
        this.comboQuartier = new ComboBox<String>();
        Apparence.remplirQuartiers(this.comboQuartier, this.gestionConteneur, true);
        this.comboType = new ComboBox<String>();
        Apparence.remplirTypes(this.comboType, true);
        this.btnFiltrer = new Button("Filtrer");
        this.btnFiltrer.setOnAction(this);
        this.comboQuartier.setOnAction(this);
        this.comboType.setOnAction(this);
        HBox filtres = new HBox(10, new Label("Quartier :"), this.comboQuartier,
                new Label("Type :"), this.comboType, this.btnFiltrer);
        filtres.setAlignment(Pos.CENTER_LEFT);

        this.listeConteneurs = new ListView<Conteneur>();
        this.listeConteneurs.setCellFactory(new FabriqueCelluleConteneur());
        VBox.setVgrow(this.listeConteneurs, Priority.ALWAYS);

        this.champTaux = new TextField();
        this.champTaux.setPromptText("0 à 100");
        this.champTaux.setPrefWidth(90);
        this.btnMettreAJourTaux = new Button("Mettre à jour le taux du conteneur sélectionné");
        this.btnMettreAJourTaux.setStyle(Apparence.STYLE_BOUTON_PRINCIPAL);
        this.btnMettreAJourTaux.setOnAction(this);
        HBox zoneTaux = new HBox(10, new Label("Taux constaté (%) :"), this.champTaux, this.btnMettreAJourTaux);
        zoneTaux.setAlignment(Pos.CENTER_LEFT);

        this.lblMessageConteneurs = new Label("");
        this.lblMessageConteneurs.setWrapText(true);

        filtrer();
        VBox onglet = new VBox(10, filtres, this.listeConteneurs, zoneTaux, this.lblMessageConteneurs);
        onglet.setPadding(new Insets(14));
        return onglet;
    }

    private void filtrer() {
        Apparence.remplirListe(this.listeConteneurs,
                this.gestionConteneur.consulterConteneurs(this.comboQuartier.getValue(), this.comboType.getValue()));
    }

    private void mettreAJourTaux() {
        Conteneur choisi = this.listeConteneurs.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            Apparence.afficherErreur(this.lblMessageConteneurs, "Veuillez d'abord sélectionner un conteneur dans la liste.");
            return;
        }
        double taux = this.gestionConteneur.lireNombre(this.champTaux.getText());
        boolean ok = this.gestionConteneur.mettreAJourTaux(choisi.getId(), taux);
        Apparence.afficherResultat(this.lblMessageConteneurs, ok, this.gestionConteneur.getMessage());
        if (ok) {
            this.champTaux.clear();
            filtrer();
            afficherTournee(); 
        }
    }

    private VBox creerOngletNotifications() {
        Label titre = new Label("Conteneurs urgents signalés (priorité >= " + Conteneur.SEUIL_URGENCE + ")");
        titre.setStyle(Apparence.STYLE_TITRE);
        this.btnActualiserNotifications = new Button("Actualiser");
        this.btnActualiserNotifications.setOnAction(this);
        this.listeNotifications = new ListView<String>();
        VBox.setVgrow(this.listeNotifications, Priority.ALWAYS);
        actualiserNotifications();
        VBox onglet = new VBox(10, titre, this.btnActualiserNotifications, this.listeNotifications);
        onglet.setPadding(new Insets(14));
        return onglet;
    }

    private void actualiserNotifications() {
        this.listeNotifications.getItems().clear();
        for (String n : this.app.getServiceNotification().getNotifications()) {
            this.listeNotifications.getItems().add(n);
        }
    }
    @Override
    public void handle(ActionEvent evenement) {
        Object source = evenement.getSource();
        if (source == this.btnGenerer) {
            genererTournee();
        } else if (source == this.btnValider) {
            validerCollecte();
        } else if (source == this.btnCloturer) {
            cloturerTournee();
        } else if (source == this.btnFiltrer || source == this.comboQuartier || source == this.comboType) {
            filtrer();
        } else if (source == this.btnMettreAJourTaux) {
            mettreAJourTaux();
        } else if (source == this.btnActualiserNotifications) {
            actualiserNotifications();
        } else if (source == this.btnDeconnexion) {
            this.app.deconnecter(this.agent);
        }
    }
}