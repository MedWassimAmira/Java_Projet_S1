package view;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import model.Conteneur;


public class CelluleConteneur extends ListCell<Conteneur> {

   
    @Override
    protected void updateItem(Conteneur conteneur, boolean vide) {
        super.updateItem(conteneur, vide);   
        if (vide || conteneur == null) {
            // Ligne vide de la liste : on n'affiche rien
            setText(null);
            setGraphic(null);
            setStyle("");
        } else {
            Label badge = new Label(conteneur.getType());
            badge.setMinWidth(82);
            badge.setStyle(Apparence.styleBadge(conteneur.getType()));
    
            setGraphic(badge);
            setText(conteneur.toString());
            setStyle(Apparence.styleLigne(conteneur.getType()));
        }
    }
}
