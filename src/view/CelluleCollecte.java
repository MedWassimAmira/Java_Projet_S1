package view;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import model.Collecte;

/**
 * Une ligne de la liste « Ma tournée » : badge coloré du type + texte de la collecte
 * (à collecter / VALIDÉE). Même principe que CelluleConteneur.
 */
// NOUVEAU (hors cours) : ListCell<T> (voir CelluleConteneur)
public class CelluleCollecte extends ListCell<Collecte> {

    @Override
    protected void updateItem(Collecte collecte, boolean vide) {
        super.updateItem(collecte, vide);
        if (vide || collecte == null) {
            setText(null);
            setGraphic(null);
            setStyle("");
        } else {
            String type = collecte.getConteneur().getType();
            String texteBadge = type;
            if (collecte.isValidee()) {
                texteBadge = "OK  " + type;
            }
            Label badge = new Label(texteBadge);
            badge.setMinWidth(100);
            badge.setStyle(Apparence.styleBadge(type));
            setGraphic(badge);
            setText(collecte.toString());
            setStyle(Apparence.styleLigne(type));
        }
    }
}

/* RÉCAPITULATIF — notions NOUVELLES : ListCell<T>, updateItem, setGraphic (voir CelluleConteneur). */
