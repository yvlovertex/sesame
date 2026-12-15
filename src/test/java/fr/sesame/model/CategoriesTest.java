package fr.sesame.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Tests du décompte des catégories.
 *
 * @author Julyan KLEIN
 */
class CategoriesTest {

    /**
     * Crée une entrée d'une catégorie donnée.
     *
     * @param categorie la catégorie
     * @return l'entrée
     */
    private static Entree dansLaCategorie(String categorie) {
        return new Entree("site", "", "", categorie, null);
    }

    @Test
    void compteLesEntreesDeChaqueCategorie() {
        Map<String, Integer> decompte = Categories.compter(List.of(
                dansLaCategorie("Web"), dansLaCategorie("Banque"), dansLaCategorie("Web")));
        assertEquals(2, decompte.get("Web"));
        assertEquals(1, decompte.get("Banque"));
        assertEquals(2, decompte.size());
    }

    @Test
    void ignoreLesEntreesSansCategorie() {
        Map<String, Integer> decompte = Categories.compter(List.of(
                dansLaCategorie(""), dansLaCategorie("  "), dansLaCategorie(null)));
        assertTrue(decompte.isEmpty());
    }

    @Test
    void rangeLesCategoriesDansLOrdreAlphabetiqueFrancais() {
        Map<String, Integer> decompte = Categories.compter(List.of(
                dansLaCategorie("Web"), dansLaCategorie("École"), dansLaCategorie("Banque")));
        // « École » doit passer avant « Web » malgré l'accent
        assertEquals(List.of("Banque", "École", "Web"), List.copyOf(decompte.keySet()));
    }

    @Test
    void desCategoriesSontProposeesParDefaut() {
        assertFalse(Categories.PAR_DEFAUT.isEmpty());
        assertTrue(Categories.PAR_DEFAUT.contains("Web"));
    }
}
