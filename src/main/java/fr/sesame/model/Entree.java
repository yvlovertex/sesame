package fr.sesame.model;

public class Entree {
    private String site, identifiant, motDePasse, categorie;
    private int id = -1;
    public Entree(String p_site, String p_identifiant, String p_motDePasse, String p_categorie, int p_id) {
        this.site = p_site;
        this.identifiant = p_identifiant;
        this.motDePasse = p_motDePasse;
        this.categorie = p_categorie;
        this.id = p_id;
    }

    public Entree(String p_site, String p_identifiant, String p_motDePasse, String p_categorie) {       
        this.site = p_site;
        this.identifiant = p_identifiant;
        this.motDePasse = p_motDePasse;
        this.categorie = p_categorie;
    }



    public String getSite() {
        return this.site;
    }
    
    public String getIdentifiant() {
        return this.identifiant;
    }
    
    public String getMotDePasse() {
        return this.motDePasse;
    }
    
    public String getCategorie() {
        return this.categorie;
    }
    public int getId() {
        return this.id;
    }

    public boolean estEnregistree() {
        return (this.id != -1);
    }
}