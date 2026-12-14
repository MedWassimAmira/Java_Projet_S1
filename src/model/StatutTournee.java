package model;

/*
 Statuts possibles d'une tournée : EN_COURS ou TERMINEE.*/

public final class StatutTournee {

    // Vu en cours : constantes avec static final
    public static final String EN_COURS = "EN_COURS";
    public static final String TERMINEE = "TERMINEE";

    // Constructeur private : personne ne peut faire new StatutTournee().
    private StatutTournee() {
    }
}
