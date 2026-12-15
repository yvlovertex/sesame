package fr.sesame.model;

import java.text.Collator;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Catégories des entrées : la liste proposée par défaut à la saisie
 * et le décompte des catégories réellement utilisées dans le coffre.
 *
 * @author Julyan KLEIN
 */
public final class Categories {

    /** Catégories proposées dans le dialogue de saisie. */
    public static final List<String> PAR_DEFAUT =
            List.of("Web", "Serveurs", "École", "Banque", "Perso");

    /**
     * Classe utilitaire : pas d'instance.
     */
    private Categories() {
    }

    /**
     * Compte les entrées de chaque catégorie, dans l'ordre alphabétique
     * français des catégories (« École » avant « Web »).
     * Les entrées sans catégorie ne sont pas comptées.
     *
     * @param entrees les entrées du coffre
     * @return pour chaque catégorie utilisée, son nombre d'entrées
     */
    public static Map<String, Integer> compter(Collection<Entree> entrees) {
        Map<String, Integer> decompte = new TreeMap<>(Collator.getInstance(Locale.FRENCH));
        for (Entree entree : entrees) {
            String categorie = entree.getCategorie();
            if (categorie != null && !categorie.isBlank()) {
                decompte.merge(categorie, 1, Integer::sum);
            }
        }
        return decompte;
    }
}
