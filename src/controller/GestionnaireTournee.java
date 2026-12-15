package controller;

import java.time.LocalDate;
import java.util.ArrayList;

import model.AgentCollecte;
import model.Collecte;
import model.Conteneur;
import model.Tournee;
import service.IGestionConteneur;
import service.IGestionTournee;

/**
 * Gère les tournées : génération (BF6), tri (RG2), validation des collectes (BF7, RG6)
 * et clôture (RG7). Suit le diagramme d'activités « Générer et réaliser une tournée ».
 */
public class GestionnaireTournee implements IGestionTournee {

    private ArrayList<Tournee> tournees;
    // RG7 : conteneurs non validés lors d'une tournée clôturée, à reprendre dans la suivante
    private ArrayList<Conteneur> conteneursReportes;
    private IGestionConteneur gestionConteneur;
    private String message;

    public GestionnaireTournee(IGestionConteneur gestionConteneur) {
        this.tournees = new ArrayList<Tournee>();
        this.conteneursReportes = new ArrayList<Conteneur>();
        this.gestionConteneur = gestionConteneur;
        this.message = "";
    }

    // =====================================================================
    // BF6 : génération de la tournée
    // =====================================================================
    @Override
    public Tournee genererTournee(AgentCollecte agent, String quartier) {
        if (agent == null) {
            this.message = "Aucun agent connecté.";
            return null;
        }
        // RG8 : le secteur de la tournée est un quartier, obligatoire
        if (quartier == null || quartier.trim().length() == 0 || quartier.equals(Conteneur.TOUS)) {
            this.message = "Veuillez choisir un quartier (RG8 : le secteur est le quartier).";
            return null;
        }
        // Choix validé par l'équipe : une seule tournée en cours par agent…
        Tournee enCours = getTourneeEnCours(agent);
        if (enCours != null) {
            this.message = "Vous avez déjà la tournée N°" + enCours.getId()
                    + " en cours. Clôturez-la avant d'en générer une nouvelle.";
            return null;
        }
        // … et une seule tournée en cours par quartier
        for (Tournee t : this.tournees) {
            if (t.estEnCours() && t.getQuartier().equalsIgnoreCase(quartier)) {
                this.message = "Une tournée est déjà en cours dans le quartier " + quartier + ".";
                return null;
            }
        }

        // Activité 1 : chargement des conteneurs du secteur
        ArrayList<Conteneur> duQuartier = this.gestionConteneur.consulterConteneurs(quartier, Conteneur.TOUS);
        ArrayList<Conteneur> candidats = new ArrayList<Conteneur>();
        for (Conteneur c : duQuartier) {
            // Activités « Calculer la priorité » + « Priorité >= 50 ? » (RG4)
            // RG7 : un conteneur reporté entre dans la tournée même sous le seuil
            if (c.doitEtreCollecte() || estReporte(c)) {
                candidats.add(c);
            }
        }
        // Les reports de ce quartier sont maintenant repris : on les retire de la liste
        retirerReportsDuQuartier(quartier);

        // Activité « Tournée vide ? »
        if (candidats.size() == 0) {
            this.message = "Aucune collecte nécessaire dans le quartier " + quartier
                    + " : aucun conteneur n'atteint le seuil de " + Conteneur.SEUIL_COLLECTE + ".";
            return null;
        }

        // Activité « Trier par priorité décroissante » (RG2 en cas d'égalité)
        ArrayList<Conteneur> tries = trierParPriorite(candidats);
        Tournee tournee = new Tournee(agent, quartier);
        for (Conteneur c : tries) {
            tournee.ajouterConteneur(c);   // crée aussi la Collecte (non validée)
        }
        this.tournees.add(tournee);
        this.message = "Tournée N°" + tournee.getId() + " générée pour " + quartier + " : "
                + tournee.getConteneurs().size() + " conteneur(s) à collecter.";
        return tournee;
    }

    /** RG7 : vrai si le conteneur a été reporté d'une tournée précédente. */
    private boolean estReporte(Conteneur c) {
        for (Conteneur r : this.conteneursReportes) {
            if (r.getId() == c.getId()) {
                return true;
            }
        }
        return false;
    }

    /** Retire de la liste des reports les conteneurs du quartier (parcours à l'envers pour remove). */
    private void retirerReportsDuQuartier(String quartier) {
        // On parcourt depuis la fin : remove(i) décale les cases suivantes (chapitre 4)
        for (int i = this.conteneursReportes.size() - 1; i >= 0; i--) {
            if (this.conteneursReportes.get(i).getQuartier().equalsIgnoreCase(quartier)) {
                this.conteneursReportes.remove(i);
            }
        }
    }

    // =====================================================================
    // RG2 : tri par priorité décroissante
    // =====================================================================
    /**
     * Tri par SÉLECTION, écrit avec des boucles for (Collections.sort n'a pas été vu).
     * Principe : on cherche le « meilleur » conteneur restant, on le retire de la copie
     * et on l'ajoute à la fin du résultat ; on recommence jusqu'à ce que la copie soit vide.
     * On n'utilise que add, get, size et remove (chapitre « La collection d'objets »).
     */
    @Override
    public ArrayList<Conteneur> trierParPriorite(ArrayList<Conteneur> conteneurs) {
        // Copie pour ne pas vider la liste reçue en paramètre
        ArrayList<Conteneur> restants = new ArrayList<Conteneur>();
        for (Conteneur c : conteneurs) {
            restants.add(c);
        }
        ArrayList<Conteneur> resultat = new ArrayList<Conteneur>();
        while (restants.size() > 0) {
            int indiceMeilleur = 0;
            for (int i = 1; i < restants.size(); i++) {
                if (passeAvant(restants.get(i), restants.get(indiceMeilleur))) {
                    indiceMeilleur = i;
                }
            }
            resultat.add(restants.get(indiceMeilleur));
            restants.remove(indiceMeilleur);
        }
        return resultat;
    }

    /** Vrai si le conteneur a doit passer AVANT le conteneur b. */
    private boolean passeAvant(Conteneur a, Conteneur b) {
        // Polymorphisme : chaque conteneur calcule SA priorité (aucun test de type)
        double pa = a.calculerPriorite();
        double pb = b.calculerPriorite();
        if (pa > pb) {
            return true;
        }
        if (pa < pb) {
            return false;
        }
        // RG2 : à priorité égale, le moins récemment collecté passe en premier
        // Vu en cours : isBefore (chapitre Date-Time, « Comparer deux dates »)
        return a.getDateDerniereCollecte().isBefore(b.getDateDerniereCollecte());
    }

    // =====================================================================
    // BF7 + RG6 : validation d'une collecte
    // =====================================================================
    @Override
    public boolean validerCollecte(Tournee tournee, Conteneur conteneur) {
        if (tournee == null) {
            this.message = "Aucune tournée sélectionnée.";
            return false;
        }
        if (conteneur == null) {
            this.message = "Veuillez choisir un conteneur de la tournée.";
            return false;
        }
        // RG6 : la tournée doit être en cours
        if (!tournee.estEnCours()) {
            this.message = "Validation refusée : la tournée N°" + tournee.getId() + " n'est pas en cours (RG6).";
            return false;
        }
        // RG6 : le conteneur doit figurer dans la tournée
        Collecte collecte = tournee.rechercherCollecte(conteneur);
        if (collecte == null) {
            this.message = "Validation refusée : le conteneur N°" + conteneur.getId()
                    + " ne figure pas dans la tournée (RG6).";
            return false;
        }
        // RG6 : il ne doit pas être déjà validé
        if (collecte.isValidee()) {
            this.message = "Validation refusée : le conteneur N°" + conteneur.getId() + " est déjà validé (RG6).";
            return false;
        }

        LocalDate aujourdHui = LocalDate.now();
        // RG6 : V = capacité × T / 100, calculé AVANT la remise à zéro du taux
        double volume = conteneur.calculerVolume();
        // RG6 : mise à jour de la Collecte (classe d'association)
        collecte.valider(volume, aujourdHui);
        // RG6 : taux à 0, date de dernière collecte, signalements désactivés (RG1),
        // agentPrevenu remis à faux (RG5)
        conteneur.viderApresCollecte(aujourdHui);

        this.message = "Collecte du conteneur N°" + conteneur.getId() + " validée : " + volume + " L collectés.";

        // RG7 : la tournée passe à TERMINEE quand tous ses conteneurs sont validés
        if (tournee.tousValides()) {
            tournee.terminer();
            this.message = this.message + " Tous les conteneurs sont validés : la tournée N°"
                    + tournee.getId() + " est terminée (RG7).";
        }
        return true;
    }

    // =====================================================================
    // RG7 : clôture à la demande de l'agent
    // =====================================================================
    @Override
    public boolean cloturerTournee(Tournee tournee) {
        if (tournee == null) {
            this.message = "Aucune tournée à clôturer.";
            return false;
        }
        if (tournee.estTerminee()) {
            this.message = "La tournée N°" + tournee.getId() + " est déjà terminée.";
            return false;
        }
        // RG7 : les conteneurs non validés reviennent dans la tournée suivante
        ArrayList<Conteneur> nonValides = tournee.getConteneursNonValides();
        for (Conteneur c : nonValides) {
            if (!estReporte(c)) {
                this.conteneursReportes.add(c);
            }
        }
        tournee.terminer();
        this.message = "Tournée N°" + tournee.getId() + " clôturée. " + nonValides.size()
                + " conteneur(s) non validé(s) reporté(s) à la prochaine tournée (RG7).";
        return true;
    }

    // =====================================================================
    // Consultation
    // =====================================================================
    @Override
    public boolean estDansTourneeEnCours(Conteneur conteneur) {
        for (Tournee t : this.tournees) {
            if (t.estEnCours() && t.contientConteneur(conteneur)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Tournee getTourneeEnCours(AgentCollecte agent) {
        for (Tournee t : this.tournees) {
            if (t.estEnCours() && t.getAgent().getId() == agent.getId()) {
                return t;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Tournee> getTournees() {
        return this.tournees;
    }

    @Override
    public ArrayList<Collecte> getCollectesValidees() {
        ArrayList<Collecte> resultat = new ArrayList<Collecte>();
        for (Tournee t : this.tournees) {
            for (Collecte col : t.getCollectes()) {
                if (col.isValidee()) {
                    resultat.add(col);
                }
            }
        }
        return resultat;
    }

    @Override
    public ArrayList<Conteneur> getConteneursReportes() {
        return this.conteneursReportes;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}

/* =====================================================================
 * RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier : aucune.
 * Le tri est un tri par sélection écrit à la main (alternative hors cours non retenue :
 * Collections.sort + Comparator, qui demande une interface générique et souvent une lambda).
 * Notions du cours : implements, ArrayList (add/get/size/remove), for, while,
 *  isBefore, polymorphisme (calculerPriorite).
 * ===================================================================== */
