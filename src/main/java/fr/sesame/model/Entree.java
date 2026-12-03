package fr.sesame;

public class Entree {
    private String site, identifiant, motDePasse, categorie;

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

}