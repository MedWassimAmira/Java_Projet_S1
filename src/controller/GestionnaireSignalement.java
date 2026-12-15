package controller;

import java.util.ArrayList;

import model.Citoyen;
import model.Conteneur;
import model.Signalement;
import service.IGestionConteneur;
import service.IGestionSignalement;

/**
 Gère les signalements des citoyens (BF3). Suit pas à pas le diagramme de séquence
 Signaler un conteneur plein
 */
public class GestionnaireSignalement implements IGestionSignalement {

    private ArrayList<Signalement> signalements;
    //  GestionnaireSignalement appelle GestionnaireConteneur
    // (rechercherConteneur). On garde une référence vers l'INTERFACE.
    private IGestionConteneur gestionConteneur;
    // Acteur secondaire « Service de notification »
    private ServiceNotification serviceNotification;
    private String message;

    public GestionnaireSignalement(IGestionConteneur gestionConteneur, ServiceNotification serviceNotification) {
        this.signalements = new ArrayList<Signalement>();
        this.gestionConteneur = gestionConteneur;
        this.serviceNotification = serviceNotification;
        this.message = "";
    }

    @Override
    public Signalement creerSignalement(Citoyen citoyen, int idConteneur, String commentaire) {
        // Message 3-4 : recherche du conteneur
        Conteneur conteneur = this.gestionConteneur.rechercherConteneur(idConteneur);

        // Fragment alt : conteneur introuvable
        if (conteneur == null) {
            this.message = "Erreur : le conteneur N°" + idConteneur + " est introuvable.";
            return null;
        }
        // Message 5 + fragment alt : trlge 9, dja signalé par ce citoyen
        if (dejaSignale(citoyen, conteneur)) {
            this.message = "Erreur : vous avez déjà signalé le conteneur N°" + idConteneur
                    + ". Un nouveau signalement sera possible après sa collecte (RG9).";
            return null;
        }

        // création (Regle 1 : le signalement est actif dès sa création)
        Signalement s = new Signalement(citoyen, conteneur, commentaire);
        // Message 9
        enregistrerSignalement(s);
        // Message 10
        conteneur.ajouterSignalement(s);
        // Messages 11-12 : cas inclus « Calculer la priorité »
        double priorite = recalculerPriorite(conteneur);

        this.message = "Signalement enregistré pour le conteneur N°" + conteneur.getId()
                + ". Nouvelle priorité : " + conteneur.getPrioriteArrondie() + ".";

        // Message 13 + fragment opt : RG5
        if (verifierUrgence(conteneur)) {
            // Message 14 : notifier l'agent
            this.serviceNotification.notifierAgent(conteneur);
            // Message 15 : ne plus prévenir l'agent avant la prochaine collecte
            conteneur.setAgentPrevenu(true);
            this.message = this.message + " Le conteneur est urgent : l'agent de collecte a été prévenu.";
        } else if (priorite >= Conteneur.SEUIL_URGENCE) {
            this.message = this.message + " (L'agent a déjà été prévenu pour ce conteneur.)";
        }
        // Message 16
        return s;
    }

    @Override
    public void enregistrerSignalement(Signalement signalement) {
        this.signalements.add(signalement);
    }

    @Override
    public double recalculerPriorite(Conteneur conteneur) {
        // Polymorphisme : la formule exécutée dépend du type réel (Plastique, Verre ou Organique).

        return conteneur.calculerPriorite();
    }

    @Override
    public boolean verifierUrgence(Conteneur conteneur) {
        // RG5 : P >= 80 ET agent pas encore prévenu depuis la dernière collecte
        return conteneur.estUrgent() && !conteneur.isAgentPrevenu();
    }

    @Override
    public boolean dejaSignale(Citoyen citoyen, Conteneur conteneur) {
        // RG9 : seuls les signalements ACTIFS comptent (après la collecte, ils sont désactivés)
        return conteneur.estSignalePar(citoyen);
    }

    @Override
    public ArrayList<Signalement> getSignalements() {
        return this.signalements;
    }

    @Override
    public ArrayList<Signalement> getSignalementsCitoyen(Citoyen citoyen) {
        ArrayList<Signalement> resultat = new ArrayList<Signalement>();
        for (Signalement s : this.signalements) {
            if (s.getCitoyen().getId() == citoyen.getId()) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}


