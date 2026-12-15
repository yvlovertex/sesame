package fr.sesame.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Tests de la classe {@link Entree}, en particulier des dates d'expiration.
 *
 * @author Julyan KLEIN
 */
class EntreeTest {

    /** Date du jour fixée, pour que les tests ne dépendent pas du jour où on les lance. */
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 14);

    /**
     * Crée une entrée qui expire à la date donnée.
     *
     * @param expiration la date d'expiration, ou {@code null}
     * @return l'entrée
     */
    private static Entree expirantLe(LocalDate expiration) {
        return new Entree("site", "moi", "secret", "Web", expiration);
    }

    @Test
    void lesAccesseursRendentLesValeursDuConstructeur() {
        Entree entree = new Entree(4, "github.com", "julyan", "secret", "Web", AUJOURDHUI);
        assertEquals(4, entree.getId());
        assertEquals("github.com", entree.getSite());
        assertEquals("julyan", entree.getIdentifiant());
        assertEquals("secret", entree.getMotDePasse());
        assertEquals("Web", entree.getCategorie());
        assertEquals(AUJOURDHUI, entree.getDateExpiration());
    }

    @Test
    void uneNouvelleEntreeNEstPasEncoreEnregistree() {
        Entree nouvelle = expirantLe(null);
        assertEquals(Entree.ID_NON_ENREGISTRE, nouvelle.getId());
        assertFalse(nouvelle.estEnregistree());
        assertTrue(new Entree(1, "s", "i", "m", "c", null).estEnregistree());
    }

    @Test
    void unMotDePasseDontLaDateEstPasseeEstExpire() {
        assertTrue(expirantLe(AUJOURDHUI.minusDays(1)).estExpiree(AUJOURDHUI));
    }

    @Test
    void unMotDePasseResteValableLeJourDeSonExpiration() {
        assertFalse(expirantLe(AUJOURDHUI).estExpiree(AUJOURDHUI));
        assertFalse(expirantLe(AUJOURDHUI.plusDays(1)).estExpiree(AUJOURDHUI));
    }

    @Test
    void unMotDePasseSansDateNExpireJamais() {
        Entree sansDate = expirantLe(null);
        assertNull(sansDate.getDateExpiration());
        assertFalse(sansDate.estExpiree(AUJOURDHUI));
        assertFalse(sansDate.expireAvant(AUJOURDHUI.plusYears(100)));
    }

    @Test
    void expireAvantExclutLaDateLimite() {
        LocalDate limite = AUJOURDHUI.plusDays(30);
        assertTrue(expirantLe(limite.minusDays(1)).expireAvant(limite));
        assertFalse(expirantLe(limite).expireAvant(limite));
        assertFalse(expirantLe(limite.plusDays(1)).expireAvant(limite));
    }

    @Test
    void unMotDePasseDejaExpireExpireAussiAvantLaLimite() {
        assertTrue(expirantLe(AUJOURDHUI.minusYears(1)).expireAvant(AUJOURDHUI.plusDays(7)));
    }
}
