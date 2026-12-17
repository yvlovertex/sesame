package fr.sesame.securite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Tests de la classe {@link Crypto} : chiffrement, déchiffrement et dérivation de clé.
 */
class CryptoTest {

    /** Sel commun à tous les tests. */
    private static byte[] sel;

    /** Chiffrement dérivé du mot de passe "maitre". */
    private static Crypto crypto;

    /**
     * Dérive la clé une seule fois : avec 600 000 itérations, c'est l'étape lente.
     *
     * @throws Exception si la dérivation échoue
     */
    @BeforeAll
    static void deriverLaCle() throws Exception {
        sel = Crypto.generateSalt();
        crypto = new Crypto("maitre", sel);
    }

    /**
     * Déchiffrer ce qu'on vient de chiffrer redonne le texte de départ.
     *
     * @throws Exception si le chiffrement échoue
     */
    @Test
    void dechiffrerRedonneLeTexteDeDepart() throws Exception {
        assertEquals("mot de passe", crypto.decrypt(crypto.encrypt("mot de passe")));
    }

    /**
     * Deux chiffrements du même texte diffèrent, grâce au vecteur d'initialisation aléatoire.
     *
     * @throws Exception si le chiffrement échoue
     */
    @Test
    void deuxChiffrementsDuMemeTexteDifferent() throws Exception {
        assertNotEquals(crypto.encrypt("secret"), crypto.encrypt("secret"));
    }

    /**
     * Une clé dérivée d'un autre mot de passe ne peut pas déchiffrer.
     *
     * @throws Exception si le chiffrement échoue
     */
    @Test
    void mauvaisMotDePasseNePeutPasDechiffrer() throws Exception {
        String chiffre = crypto.encrypt("secret");
        Crypto mauvaiseCle = new Crypto("faux", sel);
        assertThrows(Exception.class, () -> mauvaiseCle.decrypt(chiffre));
    }

    /**
     * Le même mot de passe avec le même sel redonne la même clé : c'est ce qui permet de rouvrir le coffre.
     *
     * @throws Exception si le chiffrement échoue
     */
    @Test
    void memeMotDePasseEtMemeSelRedonnentLaMemeCle() throws Exception {
        String chiffre = crypto.encrypt("secret");
        Crypto memeCle = new Crypto("maitre", sel);
        assertEquals("secret", memeCle.decrypt(chiffre));
    }

    /**
     * Deux sels générés sont différents.
     */
    @Test
    void deuxSelsSontDifferents() {
        assertFalse(Arrays.equals(Crypto.generateSalt(), Crypto.generateSalt()));
    }
}
