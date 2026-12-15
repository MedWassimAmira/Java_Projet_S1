package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import model.Utilisateur;


public class EcranConnexion implements EventHandler<ActionEvent> {

    private EcoCollecteApp app;


    private TextField champEmail;
    private PasswordField champMotDePasse;
    
    private Button btnConnexion;
    private Label lblMessage;

    public EcranConnexion(EcoCollecteApp app) {
        this.app = app;
    }

    // Construit l'écran et retourne son composant racine. 
    public BorderPane creerContenu() {
        Label titre = new Label("EcoCollecte");
        titre.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + Apparence.VERT_FONCE + ";");
        Label sousTitre = new Label("Tri et collecte intelligente des déchets");
        sousTitre.setStyle("-fx-font-size: 14px; -fx-text-fill: #4A4A4A;");

        this.champEmail = new TextField();
        this.champEmail.setPromptText("exemple : amina@ecocollecte.tn");
        this.champMotDePasse = new PasswordField();
        this.champMotDePasse.setPromptText("mot de passe");

        this.btnConnexion = new Button("Se connecter");
        this.btnConnexion.setStyle(Apparence.STYLE_BOUTON_PRINCIPAL);
        
        this.btnConnexion.setDefaultButton(true);
        
        this.btnConnexion.setOnAction(this);

        this.lblMessage = new Label("");
        this.lblMessage.setWrapText(true);
        
        GridPane formulaire = new GridPane();
        formulaire.setHgap(10);
        formulaire.setVgap(10);
        formulaire.add(new Label("Email :"), 0, 0);
        formulaire.add(this.champEmail, 1, 0);
        formulaire.add(new Label("Mot de passe :"), 0, 1);
        formulaire.add(this.champMotDePasse, 1, 1);
        formulaire.add(this.btnConnexion, 1, 2);
        this.champEmail.setPrefWidth(260);

        Label titreComptes = new Label("Comptes de test");
        titreComptes.setStyle("-fx-font-weight: bold;");
        Label comptes = new Label("Citoyen : amina@ecocollecte.tn / citoyen123\n"
                + "Agent de collecte : sami@ecocollecte.tn / agent123\n"
                + "Administrateur : admin@ecocollecte.tn / admin123");
        comptes.setStyle("-fx-text-fill: #4A4A4A;");

        VBox carte = new VBox(14, titre, sousTitre, formulaire, this.lblMessage, titreComptes, comptes);
        carte.setPadding(new Insets(30));
        carte.setMaxWidth(460);
        carte.setMaxHeight(430);
        carte.setStyle(Apparence.STYLE_PANNEAU);

        BorderPane racine = new BorderPane();
        racine.setCenter(carte);
        BorderPane.setAlignment(carte, Pos.CENTER);
        racine.setStyle("-fx-background-color: " + Apparence.FOND_APPLICATION + ";");
        return racine;
    }

    // Appelée par JavaFX
    @Override
    public void handle(ActionEvent evenement) {
        if (evenement.getSource() == this.btnConnexion) {
            connecter();
        }
    }

    private void connecter() {
        Utilisateur u = this.app.getGestionAuth().authentifier(this.champEmail.getText(),
                this.champMotDePasse.getText());
        if (u == null) {
            Apparence.afficherErreur(this.lblMessage, this.app.getGestionAuth().getMessage());
            this.champMotDePasse.clear();
        } else {
            this.app.afficherEcranSelonRole(u);
        }
    }
}
