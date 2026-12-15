package fr.sesame.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests de la recherche des mots de passe qui expirent avant une date.
 *
 * @author Julyan KLEIN
 */
class RechercheExpirationTest {

    /** Date du jour fixée pour les tests. */
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 14);

    /** Expire dans 6 mois. */
    private final Entree lointaine = new Entree("lointaine", "", "", "Web", AUJOURDHUI.plusMonths(6));

    /** Expire dans 10 jours. */
    private final Entree proche = new Entree("proche", "", "", "Web", AUJOURDHUI.plusDays(10));

    /** A expiré il y a 3 jours. */
    private final Entree expiree = new Entree("expiree", "", "", "Web", AUJOURDHUI.minusDays(3));

    /** N'expire jamais. */
    private final Entree sansDate = new Entree("sansDate", "", "", "Web", null);

    /** Toutes les entrées, dans le désordre. */
    private final List<Entree> coffre = List.of(lointaine, sansDate, proche, expiree);

    @Test
    void neRetientQueLesEntreesQuiExpirentAvantLaLimite() {
        List<Entree> resultat = RechercheExpiration.expirantAvant(coffre, AUJOURDHUI.plusMonths(1));
        assertEquals(List.of(expiree, proche), resultat);
    }

    @Test
    void trieLesResultatsDuPlusUrgentAuMoinsUrgent() {
        List<Entree> resultat = RechercheExpiration.expirantAvant(coffre, AUJOURDHUI.plusYears(1));
        assertEquals(List.of(expiree, proche, lointaine), resultat);
    }

    @Test
    void neRetientJamaisLesEntreesSansDate() {
        List<Entree> resultat = RechercheExpiration.expirantAvant(coffre, LocalDate.MAX);
        assertEquals(3, resultat.size());
        assertTrue(!resultat.contains(sansDate));
    }

    @Test
    void renvoieUneListeVideQuandRienNExpire() {
        assertTrue(RechercheExpiration.expirantAvant(coffre, AUJOURDHUI.minusYears(1)).isEmpty());
        assertTrue(RechercheExpiration.expirantAvant(List.of(), AUJOURDHUI).isEmpty());
    }
}
