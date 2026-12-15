package fr.sesame.generateur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.sesame.generateur.caracteres.Chiffres;
import fr.sesame.generateur.caracteres.JeuDeCaracteres;
import fr.sesame.generateur.caracteres.Majuscules;
import fr.sesame.generateur.caracteres.Minuscules;
import fr.sesame.generateur.caracteres.Symboles;

/**
 * Tests du générateur de mots de passe et de ses jeux de caractères.
 *
 * @author Julyan KLEIN
 */
class GenerateurTest {

    /** Nombre de tirages pour les tests qui reposent sur le hasard. */
    private static final int TIRAGES = 200;

    /** Le générateur testé. */
    private Generateur generateur;

    /**
     * Crée un générateur neuf avant chaque test.
     */
    @BeforeEach
    void preparer() {
        generateur = new Generateur();
    }

    @Test
    void leMotDePasseALaLongueurDemandee() {
        List<JeuDeCaracteres> tous = List.of(new Majuscules(), new Minuscules(), new Chiffres(), new Symboles());
        for (int longueur = 8; longueur <= 64; longueur += 8) {
            assertEquals(longueur, generateur.generer(tous, longueur, false).length());
        }
    }

    @Test
    void leMotDePasseNUtiliseQueLesJeuxChoisis() {
        for (int i = 0; i < TIRAGES; i++) {
            String motDePasse = generateur.generer(List.of(new Chiffres()), 20, false);
            assertTrue(motDePasse.matches("[0-9]+"), motDePasse);
        }
    }

    @Test
    void lesCaracteresAmbigusSontExclusSurDemande() {
        List<JeuDeCaracteres> jeux = List.of(new Majuscules(), new Minuscules(), new Chiffres());
        for (int i = 0; i < TIRAGES; i++) {
            String motDePasse = generateur.generer(jeux, 30, true);
            assertFalse(motDePasse.matches(".*[0Ol1].*"), motDePasse);
        }
    }

    @Test
    void sansJeuDeCaracteresLeMotDePasseEstVide() {
        assertEquals("", generateur.generer(List.of(), 20, false));
        assertEquals("", generateur.generer(null, 20, false));
    }

    @Test
    void uneLongueurNulleOuNegativeDonneUnMotDePasseVide() {
        assertEquals("", generateur.generer(List.of(new Chiffres()), 0, false));
        assertEquals("", generateur.generer(List.of(new Chiffres()), -5, false));
    }

    @Test
    void lEntropieVautLongueurFoisLog2DeLAlphabet() {
        // 10 chiffres : log2(10) bits par caractère
        double attendu = 12 * (Math.log(10) / Math.log(2));
        assertEquals(attendu, generateur.entropie(List.of(new Chiffres()), 12, false), 1e-9);
    }

    @Test
    void lEntropieTientCompteDesCaracteresExclus() {
        // Sans 0 et 1, il reste 8 chiffres : exactement 3 bits par caractère
        assertEquals(30.0, generateur.entropie(List.of(new Chiffres()), 10, true), 1e-9);
    }

    @Test
    void lEntropieEstNulleSansJeuDeCaracteres() {
        assertEquals(0.0, generateur.entropie(List.of(), 20, false));
    }

    @Test
    void chaqueJeuDeCaracteresAUnNomEtDesCaracteres() {
        List<JeuDeCaracteres> tous = List.of(new Majuscules(), new Minuscules(), new Chiffres(), new Symboles());
        for (JeuDeCaracteres jeu : tous) {
            assertFalse(jeu.nom().isEmpty());
            assertFalse(jeu.caracteres().isEmpty());
        }
        assertEquals(26, new Majuscules().caracteres().length());
        assertEquals(26, new Minuscules().caracteres().length());
        assertEquals(10, new Chiffres().caracteres().length());
    }
}
