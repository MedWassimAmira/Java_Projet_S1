package view;

import controller.DonneesTest;
import controller.GestionnaireAuthentification;
import controller.GestionnaireConteneur;
import controller.GestionnaireSignalement;
import controller.GestionnaireStatistiques;
import controller.GestionnaireTournee;
import controller.ServiceNotification;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import model.AgentCollecte;
import model.Citoyen;
import model.Utilisateur;
import service.IGestionAuthentification;
import service.IGestionConteneur;
import service.IGestionSignalement;
import service.IGestionStatistiques;
import service.IGestionTournee;


public class EcoCollecteApp extends Application {

    // Taille de la fenêtre 
    public static final double LARGEUR = 1180;
    public static final double HAUTEUR = 740;


    private Stage fenetre;

    private IGestionAuthentification gestionAuth;
    private IGestionConteneur gestionConteneur;
    private IGestionSignalement gestionSignalement;
    private IGestionTournee gestionTournee;
    private IGestionStatistiques gestionStatistiques;
    private ServiceNotification serviceNotification;

    @Override
    public void start(Stage stage) {
        this.fenetre = stage;
        creerGestionnaires();
        this.fenetre.setTitle("EcoCollecte : tri et collecte intelligente des déchets");
        this.fenetre.setMinWidth(980);
        this.fenetre.setMinHeight(640);
        afficherConnexion();
        this.fenetre.show();
    }

    /** Crée les gestionnaires et les relie  */
    private void creerGestionnaires() {
        GestionnaireConteneur gc = new GestionnaireConteneur();
        GestionnaireTournee gt = new GestionnaireTournee(gc);
        gc.setGestionTournee(gt);   // RG10
        this.serviceNotification = new ServiceNotification();
        this.gestionConteneur = gc;
        this.gestionTournee = gt;
        this.gestionAuth = new GestionnaireAuthentification();
        this.gestionSignalement = new GestionnaireSignalement(gc, this.serviceNotification);
        this.gestionStatistiques = new GestionnaireStatistiques(gt);
        DonneesTest.charger(this.gestionAuth, this.gestionConteneur, this.gestionSignalement, this.gestionTournee);
    }

// Navigation entre les écrans

    public void changerEcran(BorderPane racine) {
        Scene scene = new Scene(racine, LARGEUR, HAUTEUR);
        this.fenetre.setScene(scene);
    }

    public void afficherConnexion() {
        EcranConnexion ecran = new EcranConnexion(this);
        changerEcran(ecran.creerContenu());
    }


    public void afficherEcranSelonRole(Utilisateur u) {
        if (u.getRole().equals(Utilisateur.ROLE_CITOYEN)) {
            EcranCitoyen ecran = new EcranCitoyen(this, (Citoyen) u);
            changerEcran(ecran.creerContenu());
        } else if (u.getRole().equals(Utilisateur.ROLE_AGENT)) {
            EcranAgent ecran = new EcranAgent(this, (AgentCollecte) u);
            changerEcran(ecran.creerContenu());
        } else if (u.getRole().equals(Utilisateur.ROLE_ADMIN)) {
            EcranAdministrateur ecran = new EcranAdministrateur(this, u);
            changerEcran(ecran.creerContenu());
        }
    }

    /* Deconnection */
    public void deconnecter(Utilisateur u) {
        this.gestionAuth.deconnecter(u);
        afficherConnexion();
    }


    public HBox creerBandeau(String titre, Utilisateur u, Button btnDeconnexion) {
        Label lblTitre = new Label("EcoCollecte  |  " + titre);
        lblTitre.setStyle(Apparence.STYLE_TITRE_BANDEAU);
        Label lblUtilisateur = new Label(u.getNom() + " (" + u.getRole() + ")");
        lblUtilisateur.setStyle("-fx-text-fill: white;");
     
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox bandeau = new HBox(16, lblTitre, espace, lblUtilisateur, btnDeconnexion);
        bandeau.setAlignment(Pos.CENTER_LEFT);
        bandeau.setPadding(new Insets(12, 18, 12, 18));
        bandeau.setStyle("-fx-background-color: " + Apparence.VERT_FONCE + ";");
        return bandeau;
    }

    // ----- Getters -----
    public IGestionAuthentification getGestionAuth() {
        return this.gestionAuth;
    }

    public IGestionConteneur getGestionConteneur() {
        return this.gestionConteneur;
    }

    public IGestionSignalement getGestionSignalement() {
        return this.gestionSignalement;
    }

    public IGestionTournee getGestionTournee() {
        return this.gestionTournee;
    }

    public IGestionStatistiques getGestionStatistiques() {
        return this.gestionStatistiques;
    }

    public ServiceNotification getServiceNotification() {
        return this.serviceNotification;
    }


    public static void main(String[] args) {
        launch(args);
    }
}

