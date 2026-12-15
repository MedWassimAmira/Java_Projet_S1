package view;

import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;
import model.Collecte;

/**
 * Indique à une ListView<Collecte> d'utiliser nos cellules colorées.
 */
// NOUVEAU (hors cours) : Callback<P, R> + setCellFactory (voir FabriqueCelluleConteneur)
public class FabriqueCelluleCollecte implements Callback<ListView<Collecte>, ListCell<Collecte>> {

    @Override
    public ListCell<Collecte> call(ListView<Collecte> liste) {
        return new CelluleCollecte();
    }
}

/* RÉCAPITULATIF — notions NOUVELLES : Callback<P, R>, setCellFactory (voir FabriqueCelluleConteneur). */
