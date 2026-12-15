package fr.sesame.model;

import java.time.LocalDate;

/**
 * Une entrée du coffre : un mot de passe et les informations qui
 * l'accompagnent (site ou machine, identifiant, catégorie, date d'expiration).
 *
 * Une entrée est immuable : pour la modifier, on en construit une nouvelle
 * qui garde le même identifiant technique.
 *
 * @author Julyan KLEIN
 */
public class Entree {

    /** Identifiant d'une entrée qui n'a pas encore été enregistrée dans le coffre. */
    public static final int ID_NON_ENREGISTRE = -1;

    /** Identifiant technique attribué par le stockage, ou {@link #ID_NON_ENREGISTRE}. */
    private final int id;

    /** Bref descriptif : nom du site, de la machine ou du service. */
    private final String site;

    /** Nom d'utilisateur ou adresse mail. */
    private final String identifiant;

    /** Mot de passe, en clair une fois le coffre déverrouillé. */
    private final String motDePasse;

    /** Catégorie libre, utilisée pour filtrer les entrées. */
    private final String categorie;

    /** Date d'expiration du mot de passe, ou {@code null} s'il n'expire pas. */
    private final LocalDate dateExpiration;

    /**
     * Construit une entrée déjà enregistrée dans le coffre.
     *
     * @param id             identifiant technique attribué par le stockage
     * @param site           nom du site, de la machine ou du service
     * @param identifiant    nom d'utilisateur ou adresse mail
     * @param motDePasse     le mot de passe
     * @param categorie      la catégorie de l'entrée
     * @param dateExpiration la date d'expiration, ou {@code null} si aucune
     */
    public Entree(int id, String site, String identifiant, String motDePasse,
                  String categorie, LocalDate dateExpiration) {
        this.id = id;
        this.site = site;
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
        this.categorie = categorie;
        this.dateExpiration = dateExpiration;
    }

    /**
     * Construit une nouvelle entrée, pas encore enregistrée dans le coffre.
     *
     * @param site           nom du site, de la machine ou du service
     * @param identifiant    nom d'utilisateur ou adresse mail
     * @param motDePasse     le mot de passe
     * @param categorie      la catégorie de l'entrée
     * @param dateExpiration la date d'expiration, ou {@code null} si aucune
     */
    public Entree(String site, String identifiant, String motDePasse,
                  String categorie, LocalDate dateExpiration) {
        this(ID_NON_ENREGISTRE, site, identifiant, motDePasse, categorie, dateExpiration);
    }

    /**
     * Renvoie l'identifiant technique de l'entrée.
     *
     * @return l'identifiant, ou {@link #ID_NON_ENREGISTRE}
     */
    public int getId() {
        return id;
    }

    /**
     * Renvoie le nom du site, de la machine ou du service.
     *
     * @return le descriptif de l'entrée
     */
    public String getSite() {
        return site;
    }

    /**
     * Renvoie le nom d'utilisateur.
     *
     * @return l'identifiant ou l'adresse mail
     */
    public String getIdentifiant() {
        return identifiant;
    }

    /**
     * Renvoie le mot de passe en clair.
     *
     * @return le mot de passe
     */
    public String getMotDePasse() {
        return motDePasse;
    }

    /**
     * Renvoie la catégorie de l'entrée.
     *
     * @return la catégorie
     */
    public String getCategorie() {
        return categorie;
    }

    /**
     * Renvoie la date d'expiration du mot de passe.
     *
     * @return la date, ou {@code null} si le mot de passe n'expire pas
     */
    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    /**
     * Renvoie une copie de l'entrée rangée dans une autre catégorie.
     *
     * @param nouvelleCategorie la catégorie de la copie
     * @return une nouvelle entrée, identique à part la catégorie
     */
    public Entree avecCategorie(String nouvelleCategorie) {
        return new Entree(id, site, identifiant, motDePasse, nouvelleCategorie, dateExpiration);
    }

    /**
     * Indique si l'entrée a déjà été enregistrée dans le coffre.
     *
     * @return {@code true} si un identifiant lui a été attribué
     */
    public boolean estEnregistree() {
        return id != ID_NON_ENREGISTRE;
    }

    /**
     * Indique si le mot de passe a expiré à une date donnée.
     * Le mot de passe reste valable le jour même de son expiration.
     *
     * @param aujourdhui la date du jour
     * @return {@code true} si la date d'expiration est dépassée
     */
    public boolean estExpiree(LocalDate aujourdhui) {
        return dateExpiration != null && dateExpiration.isBefore(aujourdhui);
    }

    /**
     * Indique si le mot de passe expire avant une date limite.
     * Un mot de passe déjà expiré expire aussi avant la limite.
     *
     * @param limite la date limite (exclue)
     * @return {@code true} si la date d'expiration est antérieure à la limite
     */
    public boolean expireAvant(LocalDate limite) {
        return dateExpiration != null && dateExpiration.isBefore(limite);
    }
}
