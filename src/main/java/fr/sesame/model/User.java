package fr.sesame.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String nom_utilisateur;
    private String mdp;
    private String pass_phrase;

    private List<String> liste_mdp;

    public String getNom_utilisateur() {
        return this.nom_utilisateur;
    }
    public void setNom_utilisateur(String nom) {
        this.nom_utilisateur = nom;
    }

}
