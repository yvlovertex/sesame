package fr.sesame.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests de l'ajout, du renommage et de la suppression des catégories.
 *
 * @author Julyan KLEIN
 */
class GestionnaireCategoriesTest {

    /** Le gestionnaire testé, avec Banque, École et Web. */
    private GestionnaireCategories gestionnaire;

    /** Des entrées réparties dans les catégories. */
    private List<Entree> entrees;

    /**
     * Prépare trois catégories et trois entrées avant chaque test.
     */
    @BeforeEach
    void preparer() {
        gestionnaire = new GestionnaireCategories(List.of("Web", "École", "Banque"));
        entrees = new ArrayList<>(List.of(
                new Entree(1, "github.com", "moi", "secret", "Web", LocalDate.of(2027, 1, 1)),
                new Entree(2, "ametice", "moi", "secret", "École", null),
                new Entree(3, "gitlab.com", "moi", "secret", "Web", null)));
    }

    @Test
    void lesCategoriesSontTrieesDansLOrdreFrancais() {
        assertEquals(List.of("Banque", "École", "Web"), gestionnaire.getCategories());
    }

    @Test
    void lesDoublonsEtLesNomsVidesDeDepartSontIgnores() {
        GestionnaireCategories g = new GestionnaireCategories(List.of("Web", "web", " ", "Perso "));
        assertEquals(List.of("Perso", "Web"), g.getCategories());
    }

    @Test
    void ajouterRangeLaNouvelleCategorieALaBonnePlace() {
        assertEquals("Perso", gestionnaire.ajouter("  Perso "));
        assertEquals(List.of("Banque", "École", "Perso", "Web"), gestionnaire.getCategories());
    }

    @Test
    void ajouterRefuseUnNomVideTropLongOuDejaPris() {
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouter("   "));
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouter(null));
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouter("x".repeat(31)));
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouter("WEB"));
        assertEquals(3, gestionnaire.getCategories().size());
    }

    @Test
    void renommerMetAJourLesEntreesDeLaCategorie() {
        int modifiees = gestionnaire.renommer("Web", "Internet", entrees);

        assertEquals(2, modifiees);
        assertEquals("Internet", entrees.get(0).getCategorie());
        assertEquals("École", entrees.get(1).getCategorie());
        assertEquals("Internet", entrees.get(2).getCategorie());
        assertTrue(gestionnaire.contient("Internet"));
        assertFalse(gestionnaire.contient("Web"));
    }

    @Test
    void renommerGardeLeResteDeLEntree() {
        gestionnaire.renommer("Web", "Internet", entrees);
        Entree github = entrees.get(0);
        assertEquals(1, github.getId());
        assertEquals("github.com", github.getSite());
        assertEquals(LocalDate.of(2027, 1, 1), github.getDateExpiration());
    }

    @Test
    void renommerPermetDeChangerSeulementLesMajuscules() {
        gestionnaire.renommer("Web", "WEB", entrees);
        assertEquals(List.of("Banque", "École", "WEB"), gestionnaire.getCategories());
    }

    @Test
    void renommerRefuseUnNomDejaPrisOuUneCategorieInconnue() {
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.renommer("Web", "banque", entrees));
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.renommer("Inconnue", "Perso", entrees));
        assertEquals("Web", entrees.get(0).getCategorie());
    }

    @Test
    void supprimerLaisseLesEntreesSansCategorie() {
        int modifiees = gestionnaire.supprimer("Web", entrees);

        assertEquals(2, modifiees);
        assertEquals("", entrees.get(0).getCategorie());
        assertEquals("", entrees.get(2).getCategorie());
        assertEquals(List.of("Banque", "École"), gestionnaire.getCategories());
    }

    @Test
    void compterEntreesCompteUneCategorie() {
        assertEquals(2, GestionnaireCategories.compterEntrees("Web", entrees));
        assertEquals(0, GestionnaireCategories.compterEntrees("Banque", entrees));
    }
}
