package controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
// Vu en cours : DateTimeParseException interceptée avec try / catch (chapitre Date-Time, diapo 12)
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import model.Conteneur;
import model.Organique;
import model.Plastique;
import model.Verre;
import service.IGestionConteneur;
import service.IGestionTournee;

/**
 * Gère la collection des conteneurs : ajout, modification, suppression, consultation,
 * recherche (BF2, BF8, BF9) et contrôle des données (RG10).
 */
// Vu en cours : implements (ProduitController implements IGestionProduit)
public class GestionnaireConteneur implements IGestionConteneur {

    // Vu en cours : liste polymorphique (TD 3 : ArrayList<Courrier> dans Poste)
    private ArrayList<Conteneur> conteneurs;
    // RG10 : pour savoir si un conteneur est dans une tournée en cours.
    // Le type est l'INTERFACE : ce gestionnaire ne dépend pas de la classe concrète.
    private IGestionTournee gestionTournee;
    private String message;

    public GestionnaireConteneur() {
        this.conteneurs = new ArrayList<Conteneur>();
        this.gestionTournee = null;
        this.message = "";
    }

    @Override
    public void setGestionTournee(IGestionTournee gestionTournee) {
        this.gestionTournee = gestionTournee;
    }

    // =====================================================================
    // BF2 : consultation filtrée
    // =====================================================================
    @Override
    public ArrayList<Conteneur> consulterConteneurs(String quartier, String type) {
        ArrayList<Conteneur> resultat = new ArrayList<Conteneur>();
        for (Conteneur c : this.conteneurs) {
            if (correspondQuartier(c, quartier) && correspondType(c, type)) {
                resultat.add(c);
            }
        }
        return resultat;
    }

    /** Vrai si pas de filtre de quartier, ou si le quartier correspond (RG8). */
    private boolean correspondQuartier(Conteneur c, String quartier) {
        if (quartier == null || quartier.length() == 0 || quartier.equals(Conteneur.TOUS)) {
            return true;
        }
        return c.getQuartier().equalsIgnoreCase(quartier);
    }

    /** Vrai si pas de filtre de type, ou si le type correspond. */
    private boolean correspondType(Conteneur c, String type) {
        if (type == null || type.length() == 0 || type.equals(Conteneur.TOUS)) {
            return true;
        }
        // Pas d'instanceof : getType() est redéfinie dans chaque sous-classe (polymorphisme)
        return c.getType().equals(type);
    }

    // =====================================================================
    // RG10 : contrôle des données
    // =====================================================================
    @Override
    public String verifierDonnees(String adresse, String quartier, double capacite, double taux) {
        // RG10 : adresse obligatoire
        if (adresse == null || adresse.trim().length() == 0) {
            return "L'adresse est obligatoire.";
        }
        // RG10 : quartier obligatoire
        if (quartier == null || quartier.trim().length() == 0) {
            return "Le quartier est obligatoire.";
        }
        // RG10 : capacité strictement positive
        if (capacite <= 0) {
            return "La capacité doit être un nombre strictement positif (en litres).";
        }
        // RG10 : taux entre 0 et 100
        if (taux < 0 || taux > 100) {
            return "Le taux de remplissage doit être un nombre entre 0 et 100.";
        }
        return "";
    }

    /** RG10 : le type est obligatoire et doit être Plastique, Verre ou Organique. */
    private boolean typeValide(String type) {
        if (type == null) {
            return false;
        }
        return type.equals(Conteneur.TYPE_PLASTIQUE) || type.equals(Conteneur.TYPE_VERRE)
                || type.equals(Conteneur.TYPE_ORGANIQUE);
    }

    @Override
    public double lireNombre(String texte) {
        if (texte == null || texte.trim().length() == 0) {
            return -1;
        }
        // NOUVEAU (hors cours) : String.replace
        // Explication : remplace chaque virgule par un point, pour accepter « 12,5 » comme « 12.5 ».
        // À rechercher : "java String replace"
        String nettoye = texte.trim().replace(',', '.');
        // Proche du cours : try / catch (vu avec DateTimeParseException)
        try {
            // NOUVEAU (hors cours) : Double.parseDouble et NumberFormatException
            // Explication : convertit un texte (saisi dans un champ de l'interface) en double.
            //   Si le texte n'est pas un nombre (« abc »), Java lève une NumberFormatException,
            //   interceptée exactement comme DateTimeParseException dans le cours.
            //   Avec Scanner on utilisait nextDouble() ; un champ JavaFX donne toujours un String.
            // À rechercher : "java Double.parseDouble", "NumberFormatException try catch"
            return Double.parseDouble(nettoye);
        } catch (NumberFormatException e) {
            return -1;   // -1 est toujours refusé : capacité > 0 et taux entre 0 et 100
        }
    }

    @Override
    public LocalDate lireDate(String texte) {
        if (texte == null || texte.trim().length() == 0) {
            return null;
        }
        // Vu en cours : DateTimeFormatter.ofPattern("dd/MM/yyyy") + LocalDate.parse + try/catch
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            LocalDate date = LocalDate.parse(texte.trim(), f);
            // Piège : avec "dd/MM/yyyy", Java CORRIGE en silence 31/02/2026 en 28/02/2026
            // (pas d'exception). On reformate donc la date lue et on la compare au texte saisi :
            // s'ils diffèrent, c'est que la date n'existait pas.
            if (!date.format(f).equals(texte.trim())) {
                return null;
            }
            return date;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // =====================================================================
    // BF9 : ajout, modification, suppression
    // =====================================================================
    @Override
    public boolean ajouterConteneur(Conteneur conteneur) {
        if (conteneur == null) {
            this.message = "Le type de conteneur est obligatoire (Plastique, Verre ou Organique).";
            return false;
        }
        String erreur = verifierDonnees(conteneur.getAdresse(), conteneur.getQuartier(),
                conteneur.getCapacite(), conteneur.getTauxRemplissage());
        if (erreur.length() > 0) {
            this.message = erreur;
            return false;
        }
        this.conteneurs.add(conteneur);
        this.message = "Conteneur N°" + conteneur.getId() + " (" + conteneur.getType() + ") ajouté.";
        return true;
    }

    @Override
    public boolean ajouterConteneur(String type, String adresse, String quartier, double capacite,
                                    double taux, LocalDate dateDerniereCollecte) {
        // RG10 : type obligatoire
        if (!typeValide(type)) {
            this.message = "Le type est obligatoire : Plastique, Verre ou Organique.";
            return false;
        }
        // Contrôle AVANT de créer l'objet (sinon le compteur d'identifiant avancerait pour rien)
        String erreur = verifierDonnees(adresse, quartier, capacite, taux);
        if (erreur.length() > 0) {
            this.message = erreur;
            return false;
        }
        LocalDate date = dateDerniereCollecte;
        if (date == null) {
            date = LocalDate.now();   // conteneur neuf : J = 0
        }
        if (date.isAfter(LocalDate.now())) {
            this.message = "La date de dernière collecte ne peut pas être dans le futur.";
            return false;
        }
        // Vu en cours : variable de type classe mère qui reçoit un objet d'une classe fille
        // (questions de réflexion n° 14). La création est le SEUL endroit où l'on choisit la
        // classe concrète : ensuite tout le programme manipule un « Conteneur ».
        Conteneur c;
        if (type.equals(Conteneur.TYPE_PLASTIQUE)) {
            c = new Plastique(adresse.trim(), quartier.trim(), capacite, taux, date);
        } else if (type.equals(Conteneur.TYPE_VERRE)) {
            c = new Verre(adresse.trim(), quartier.trim(), capacite, taux, date);
        } else {
            c = new Organique(adresse.trim(), quartier.trim(), capacite, taux, date);
        }
        return ajouterConteneur(c);
    }

    @Override
    public boolean modifierConteneur(int id, String adresse, String quartier, double capacite, double taux) {
        Conteneur c = rechercherConteneur(id);
        if (c == null) {
            this.message = "Conteneur N°" + id + " introuvable.";
            return false;
        }
        String erreur = verifierDonnees(adresse, quartier, capacite, taux);
        if (erreur.length() > 0) {
            this.message = erreur;
            return false;
        }
        c.setAdresse(adresse.trim());
        c.setQuartier(quartier.trim());
        c.setCapacite(capacite);
        c.setTauxRemplissage(taux);
        this.message = "Conteneur N°" + id + " modifié.";
        return true;
    }

    @Override
    public boolean supprimerConteneur(int id) {
        // Vu en cours : on cherche l'indice, puis remove(indice) (chapitre 4)
        for (int i = 0; i < this.conteneurs.size(); i++) {
            Conteneur c = this.conteneurs.get(i);
            if (c.getId() == id) {
                // RG10 : un conteneur inclus dans une tournée en cours ne peut pas être supprimé
                if (this.gestionTournee != null && this.gestionTournee.estDansTourneeEnCours(c)) {
                    this.message = "Suppression refusée : le conteneur N°" + id
                            + " fait partie d'une tournée en cours (RG10).";
                    return false;
                }
                this.conteneurs.remove(i);
                this.message = "Conteneur N°" + id + " supprimé.";
                return true;
            }
        }
        this.message = "Conteneur N°" + id + " introuvable.";
        return false;
    }

    // =====================================================================
    // Recherche et BF8
    // =====================================================================
    @Override
    public Conteneur rechercherConteneur(int id) {
        for (Conteneur c : this.conteneurs) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    @Override
    public boolean mettreAJourTaux(int id, double taux) {
        Conteneur c = rechercherConteneur(id);
        if (c == null) {
            this.message = "Conteneur N°" + id + " introuvable.";
            return false;
        }
        // RG10 : taux entre 0 et 100
        if (taux < 0 || taux > 100) {
            this.message = "Le taux de remplissage doit être un nombre entre 0 et 100.";
            return false;
        }
        c.setTauxRemplissage(taux);
        // RG5 : pas de notification ici (l'agent n'est prévenu QUE lors d'un signalement)
        this.message = "Taux du conteneur N°" + id + " mis à jour : " + taux
                + " %. Nouvelle priorité : " + c.getPrioriteArrondie() + ".";
        return true;
    }

    // =====================================================================
    // Consultation
    // =====================================================================
    @Override
    public ArrayList<Conteneur> getConteneurs() {
        return this.conteneurs;
    }

    @Override
    public String getFicheDeTri(String type) {
        // On demande la fiche à un conteneur existant de ce type : c'est sa propre version
        // redéfinie de getDechetsAcceptes() qui s'exécute (liaison dynamique).
        // On évite ainsi de créer des objets « exemple » qui feraient avancer le compteur d'identifiants.
        for (Conteneur c : this.conteneurs) {
            if (c.getType().equals(type)) {
                return c.getDechetsAcceptes();
            }
        }
        return "Aucun conteneur de ce type n'est encore installé.";
    }

    @Override
    public ArrayList<String> getQuartiers() {
        ArrayList<String> quartiers = new ArrayList<String>();
        for (Conteneur c : this.conteneurs) {
            // On n'ajoute le quartier que s'il n'est pas déjà dans la liste
            boolean dejaPresent = false;
            for (String q : quartiers) {
                if (q.equalsIgnoreCase(c.getQuartier())) {
                    dejaPresent = true;
                }
            }
            if (!dejaPresent) {
                quartiers.add(c.getQuartier());
            }
        }
        return quartiers;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier :
 *  1. Double.parseDouble + NumberFormatException (lireNombre).
 *     Alternative proche du cours : Scanner.nextDouble(), impossible avec un champ JavaFX
 *     qui renvoie toujours un String. Le try/catch est le même que pour les dates.
 *  2. String.replace (accepter la virgule décimale).
 *  3. trim() / equalsIgnoreCase() (déjà expliqués dans GestionnaireAuthentification).
 * Notions du cours : implements, surcharge (ajouterConteneur ×2), polymorphisme,
 *  ArrayList (add, get, size, remove), try/catch DateTimeParseException, LocalDate.
 * ===================================================================== */
