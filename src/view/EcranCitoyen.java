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
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Citoyen;
import model.Conteneur;
import model.Signalement;
import service.IGestionConteneur;
import service.IGestionSignalement;

public class EcranCitoyen implements EventHandler<ActionEvent> {

    private EcoCollecteApp app;
    private Citoyen citoyen;
    private IGestionConteneur gestionConteneur;
    private IGestionSignalement gestionSignalement;

    private ComboBox<String> comboQuartier;
    private ComboBox<String> comboType;
    private ListView<Conteneur> listeConteneurs;
    private TextArea champCommentaire;
    private ListView<Signalement> listeSignalements;

    private Button btnFiltrer;
    private Button btnSignaler;
    private Button btnActualiserSignalements;
    private Button btnDeconnexion;
    private Label lblMessage;

    public EcranCitoyen(EcoCollecteApp app, Citoyen citoyen) {
        this.app = app;
        this.citoyen = citoyen;
        this.gestionConteneur = app.getGestionConteneur();
        this.gestionSignalement = app.getGestionSignalement();
    }

    public BorderPane creerContenu() {
        this.btnDeconnexion = new Button("Se déconnecter");
        this.btnDeconnexion.setOnAction(this);


        TabPane onglets = new TabPane();
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        onglets.getTabs().add(new Tab("Conteneurs et signalement", creerOngletConteneurs()));
        onglets.getTabs().add(new Tab("Fiche de tri", creerOngletFicheDeTri()));
        onglets.getTabs().add(new Tab("Mes signalements", creerOngletSignalements()));

        BorderPane racine = new BorderPane();
        racine.setTop(this.app.creerBandeau("Espace citoyen", this.citoyen, this.btnDeconnexion));
        racine.setCenter(onglets);
        racine.setStyle("-fx-background-color: " + Apparence.FOND_APPLICATION + ";");

        filtrer();   
        return racine;
    }

    // Onglet 1 : conteneurs (BF2) + signalement (BF3)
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
                new Label("Type :"), this.comboType, this.btnFiltrer, creerLegende());
        filtres.setAlignment(Pos.CENTER_LEFT);

        this.listeConteneurs = new ListView<Conteneur>();
        this.listeConteneurs.setCellFactory(new FabriqueCelluleConteneur());
 
        VBox.setVgrow(this.listeConteneurs, Priority.ALWAYS);

        Label titreSignal = new Label("Signaler le conteneur sélectionné comme plein");
        titreSignal.setStyle(Apparence.STYLE_TITRE);
        this.champCommentaire = new TextArea();
        this.champCommentaire.setPromptText("Commentaire (facultatif)");
        this.champCommentaire.setPrefRowCount(2);
        this.champCommentaire.setWrapText(true);
        this.btnSignaler = new Button("Signaler ce conteneur");
        this.btnSignaler.setStyle(Apparence.STYLE_BOUTON_PRINCIPAL);
        this.btnSignaler.setOnAction(this);
        this.lblMessage = new Label("Cliquez sur un conteneur dans la liste, puis sur « Signaler ce conteneur ».");
        this.lblMessage.setWrapText(true);

        VBox zoneSignal = new VBox(8, titreSignal, this.champCommentaire, this.btnSignaler, this.lblMessage);
        zoneSignal.setPadding(new Insets(12));
        zoneSignal.setStyle(Apparence.STYLE_PANNEAU);

        VBox onglet = new VBox(10, filtres, this.listeConteneurs, zoneSignal);
        onglet.setPadding(new Insets(14));
        return onglet;
    }

    private HBox creerLegende() {
        Label p = new Label(Conteneur.TYPE_PLASTIQUE);
        p.setStyle(Apparence.styleBadge(Conteneur.TYPE_PLASTIQUE));
        Label v = new Label(Conteneur.TYPE_VERRE);
        v.setStyle(Apparence.styleBadge(Conteneur.TYPE_VERRE));
        Label o = new Label(Conteneur.TYPE_ORGANIQUE);
        o.setStyle(Apparence.styleBadge(Conteneur.TYPE_ORGANIQUE));
        HBox legende = new HBox(6, p, v, o);
        legende.setPadding(new Insets(0, 0, 0, 20));
        legende.setAlignment(Pos.CENTER_LEFT);
        return legende;
    }

    private void filtrer() {
        String quartier = this.comboQuartier.getValue();
        String type = this.comboType.getValue();
        Apparence.remplirListe(this.listeConteneurs, this.gestionConteneur.consulterConteneurs(quartier, type));
    }

    private void signaler() {
        Conteneur choisi = this.listeConteneurs.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            Apparence.afficherErreur(this.lblMessage, "Veuillez d'abord sélectionner un conteneur dans la liste.");
            return;
        }
        Signalement s = this.gestionSignalement.creerSignalement(this.citoyen, choisi.getId(),
                this.champCommentaire.getText());
        Apparence.afficherResultat(this.lblMessage, s != null, this.gestionSignalement.getMessage());
        if (s != null) {
            this.champCommentaire.clear();
            filtrer();   
            actualiserSignalements();
        }
    }

    // Onglet 2 : fiche de tri 
    private VBox creerOngletFicheDeTri() {
        Label titre = new Label("Dans quel conteneur jeter mes déchets ?");
        titre.setStyle(Apparence.STYLE_TITRE);
        VBox onglet = new VBox(14, titre);
        String[] types = {Conteneur.TYPE_PLASTIQUE, Conteneur.TYPE_VERRE, Conteneur.TYPE_ORGANIQUE};
        for (int i = 0; i < types.length; i++) {
            onglet.getChildren().add(creerCarteTri(types[i]));
        }
        onglet.setPadding(new Insets(18));
        return onglet;
    }

    /** Une carte colorée par type de déchet. */
    private VBox creerCarteTri(String type) {
        Label nom = new Label("Conteneur " + type);
        nom.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + Apparence.couleurForte(type) + ";");
        Label texte = new Label(this.gestionConteneur.getFicheDeTri(type));
        texte.setWrapText(true);
        texte.setStyle("-fx-font-size: 13px;");
        VBox carte = new VBox(6, nom, texte);
        carte.setPadding(new Insets(14));
        carte.setStyle("-fx-background-color: " + Apparence.couleurClaire(type) + "; -fx-border-color: "
                + Apparence.couleurForte(type) + "; -fx-border-width: 0 0 0 8;");
        return carte;
    }

    // Onglet 3 : mes signalements
    private VBox creerOngletSignalements() {
        Label titre = new Label("Mes signalements (un signalement redevient inactif après la collecte, RG1)");
        titre.setStyle(Apparence.STYLE_TITRE);
        this.btnActualiserSignalements = new Button("Actualiser");
        this.btnActualiserSignalements.setOnAction(this);
        this.listeSignalements = new ListView<Signalement>();
        VBox.setVgrow(this.listeSignalements, Priority.ALWAYS);
        actualiserSignalements();
        VBox onglet = new VBox(10, titre, this.btnActualiserSignalements, this.listeSignalements);
        onglet.setPadding(new Insets(14));
        return onglet;
    }

    private void actualiserSignalements() {
        this.listeSignalements.getItems().clear();
        for (Signalement s : this.gestionSignalement.getSignalementsCitoyen(this.citoyen)) {
            this.listeSignalements.getItems().add(s);
        }
    }

    // Gestion des clics
    @Override
    public void handle(ActionEvent evenement) {
        Object source = evenement.getSource();
        if (source == this.btnFiltrer || source == this.comboQuartier || source == this.comboType) {
            filtrer();
        } else if (source == this.btnSignaler) {
            signaler();
        } else if (source == this.btnActualiserSignalements) {
            actualiserSignalements();
        } else if (source == this.btnDeconnexion) {
            this.app.deconnecter(this.citoyen);
        }
    }
}