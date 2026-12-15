package view;

import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;
import model.Conteneur;

/**
 * Indique à une ListView<Conteneur> d'utiliser nos cellules colorées :
 *   liste.setCellFactory(new FabriqueCelluleConteneur());
 */
// NOUVEAU (hors cours) : l'interface Callback<P, R> et setCellFactory
// Explication : setCellFactory attend un objet qui IMPLÉMENTE l'interface Callback
//   (implements, vu en cours avec IGestionProduit). Sa seule méthode call(…) doit fabriquer
//   une nouvelle cellule. Les deux types entre < > sont le paramètre (la ListView) et le
//   résultat (la cellule) : c'est un générique comme ArrayList<Type>, mais avec deux types.
//   On l'écrit souvent avec une lambda : liste.setCellFactory(l -> new CelluleConteneur());
//   la lambda n'a pas été vue en cours, on a donc préféré une vraie classe.
// À rechercher : "javafx setCellFactory Callback", "java lambda expression"
public class FabriqueCelluleConteneur implements Callback<ListView<Conteneur>, ListCell<Conteneur>> {

    @Override
    public ListCell<Conteneur> call(ListView<Conteneur> liste) {
        return new CelluleConteneur();
    }
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier :
 *  1. Interface Callback<P, R> (générique à deux types) et setCellFactory.
 *     Alternative hors cours non retenue : une lambda (l -> new CelluleConteneur()).
 * Notions du cours : implements, @Override.
 * ===================================================================== */
