package controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import model.Conteneur;

/**
 * Service de notification (acteur secondaire du diagramme de cas d'utilisation).
 * Il « ne déclenche rien » : il est sollicité par GestionnaireSignalement pour prévenir
 * l'agent d'un conteneur urgent (RG5). Ici, la notification est un message stocké dans
 * une liste et affiché dans l'écran de l'agent (pas d'envoi de SMS ni d'email).
 */
public class ServiceNotification {

    private ArrayList<String> notifications;

    public ServiceNotification() {
        this.notifications = new ArrayList<String>();
    }

    /** RG5 : prévient l'agent qu'un conteneur a atteint le seuil d'urgence. */
    public void notifierAgent(Conteneur c) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String texte = "URGENT (" + LocalDate.now().format(f) + ") : conteneur N°" + c.getId()
                + " " + c.getType() + ", " + c.getAdresse() + " à " + c.getQuartier()
                + " : priorité " + c.getPrioriteArrondie() + " (seuil d'urgence "
                + Conteneur.SEUIL_URGENCE + ").";
        this.notifications.add(texte);
    }

    public ArrayList<String> getNotifications() {
        return this.notifications;
    }
}

/* RÉCAPITULATIF — notions NOUVELLES (hors cours) dans ce fichier : aucune. */
