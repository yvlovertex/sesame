package fr.sesame.model;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Liste des catégories que l'utilisateur peut choisir pour ses entrées,
 * et règles pour en ajouter, en renommer ou en supprimer.
 *
 * Renommer ou supprimer une catégorie met aussi à jour les entrées qui
 * l'utilisent : une entrée dont la catégorie est supprimée passe
 * « sans catégorie » (chaîne vide).
 *
 * Cette classe ne dépend pas de l'interface graphique : elle peut être testée seule.
 *
 * @author Julyan KLEIN
 */
public class GestionnaireCategories {

    /** Longueur maximale du nom d'une catégorie. */
    public static final int LONGUEUR_MAX = 30;

    /** Ordre alphabétique français (« École » avant « Web »). */
    private static final Collator ORDRE = Collator.getInstance(Locale.FRENCH);

    /** Les catégories, toujours triées. */
    private final List<String> categories;

    /**
     * Construit la liste à partir de catégories de départ.
     * Les noms vides ou en double sont ignorés.
     *
     * @param depart les catégories de départ, par exemple {@link Categories#PAR_DEFAUT}
     */
    public GestionnaireCategories(Collection<String> depart) {
        categories = new ArrayList<>();
        for (String nom : depart) {
            if (nom != null && !nom.isBlank() && trouver(nom.strip()) == null) {
                categories.add(nom.strip());
            }
        }
        trier();
    }

    /**
     * Renvoie les catégories dans l'ordre alphabétique.
     *
     * @return une vue non modifiable de la liste
     */
    public List<String> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    /**
     * Indique si une catégorie existe, sans tenir compte des majuscules.
     *
     * @param nom le nom cherché
     * @return {@code true} si elle existe
     */
    public boolean contient(String nom) {
        return nom != null && trouver(nom.strip()) != null;
    }

    /**
     * Ajoute une catégorie.
     *
     * @param nom le nom de la nouvelle catégorie
     * @return le nom réellement ajouté, sans espaces au début ni à la fin
     * @throws IllegalArgumentException si le nom est vide, trop long ou déjà pris
     */
    public String ajouter(String nom) {
        String propre = verifierNom(nom, null);
        categories.add(propre);
        trier();
        
        return propre;
    }

    /**
     * Renomme une catégorie et met à jour les entrées qui l'utilisent.
     *
     * @param ancien  le nom actuel
     * @param nouveau le nouveau nom
     * @param entrees les entrées du coffre ; celles de la catégorie y sont remplacées
     * @return le nombre d'entrées modifiées
     * @throws IllegalArgumentException si la catégorie n'existe pas ou si le nouveau nom est invalide
     */
    public int renommer(String ancien, String nouveau, List<Entree> entrees) {
        String existant = trouverOuErreur(ancien);
        String propre = verifierNom(nouveau, existant);

        categories.set(categories.indexOf(existant), propre);
        trier();
        return changerCategorie(entrees, existant, propre);
    }

    /**
     * Supprime une catégorie ; les entrées qui l'utilisaient passent sans catégorie.
     *
     * @param nom     la catégorie à supprimer
     * @param entrees les entrées du coffre ; celles de la catégorie y sont remplacées
     * @return le nombre d'entrées modifiées
     * @throws IllegalArgumentException si la catégorie n'existe pas
     */
    public int supprimer(String nom, List<Entree> entrees) {
        String existant = trouverOuErreur(nom);
        categories.remove(existant);
        return changerCategorie(entrees, existant, "");
    }

    /**
     * Compte les entrées d'une catégorie.
     *
     * @param nom     la catégorie
     * @param entrees les entrées du coffre
     * @return le nombre d'entrées de cette catégorie
     */
    public static int compterEntrees(String nom, Collection<Entree> entrees) {
        int nombre = 0;
        for (Entree entree : entrees) {
            if (nom.equals(entree.getCategorie())) {
                nombre++;
            }
        }
        return nombre;
    }

    /**
     * Vérifie qu'un nom peut être utilisé pour une catégorie.
     *
     * @param nom       le nom proposé
     * @param permis    un nom existant que le nouveau nom a le droit de reprendre
     *                  (pour changer seulement les majuscules), ou {@code null}
     * @return le nom sans espaces au début ni à la fin
     * @throws IllegalArgumentException si le nom est vide, trop long ou déjà pris
     */
    private String verifierNom(String nom, String permis) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est vide.");
        }
        String propre = nom.strip();
        if (propre.length() > LONGUEUR_MAX) {
            throw new IllegalArgumentException("Le nom ne doit pas dépasser " + LONGUEUR_MAX + " caractères.");
        }
        String doublon = trouver(propre);
        if (doublon != null && !doublon.equals(permis)) {
            throw new IllegalArgumentException("La catégorie « " + doublon + " » existe déjà.");
        }
        return propre;
    }

    /**
     * Cherche une catégorie sans tenir compte des majuscules.
     *
     * @param nom le nom cherché
     * @return le nom tel qu'il est enregistré, ou {@code null}
     */
    private String trouver(String nom) {
        for (String categorie : categories) {
            if (categorie.equalsIgnoreCase(nom)) {
                return categorie;
            }
        }
        return null;
    }

    /**
     * Cherche une catégorie qui doit exister.
     *
     * @param nom le nom cherché
     * @return le nom tel qu'il est enregistré
     * @throws IllegalArgumentException si elle n'existe pas
     */
    private String trouverOuErreur(String nom) {
        String existant = (nom == null) ? null : trouver(nom.strip());
        if (existant == null) {
            throw new IllegalArgumentException("La catégorie « " + nom + " » n'existe pas.");
        }
        return existant;
    }

    /**
     * Remplace, dans la liste des entrées, celles d'une catégorie par des copies
     * rangées dans une autre catégorie.
     *
     * @param entrees les entrées du coffre
     * @param ancienne la catégorie à remplacer
     * @param nouvelle la nouvelle catégorie (chaîne vide pour aucune)
     * @return le nombre d'entrées remplacées
     */
    private static int changerCategorie(List<Entree> entrees, String ancienne, String nouvelle) {
        int modifiees = 0;
        for (int i = 0; i < entrees.size(); i++) {
            Entree entree = entrees.get(i);
            if (ancienne.equals(entree.getCategorie())) {
                entrees.set(i, entree.avecCategorie(nouvelle));
                modifiees++;
            }
        }
        return modifiees;
    }

    /**
     * Range les catégories dans l'ordre alphabétique français.
     */
    private void trier() {
        categories.sort(ORDRE);
    }
}
