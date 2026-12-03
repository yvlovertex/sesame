package fr.sesame.generateur;

import java.security.SecureRandom;
import java.util.List;

import fr.sesame.generateur.caracteres.JeuDeCaracteres;

/**
 * Génère des mots de passe aléatoires à partir d'un ensemble de
 * jeux de caractères choisis par l'utilisateur.
 *
 * Cette classe ne connaît aucune implémentation concrète de
 * {@link JeuDeCaracteres} : c'est le principe du patron Stratégie.
 *
 * @author Julyan KLEIN
 */
public class Generateur {

    /** Caractères ambigus, retirés sur demande. */
    private static final String AMBIGUS = "0Ol1";

    /** Source d'aléa cryptographique. */
    private SecureRandom alea;

    /**
     * Construit un générateur.
     */
    public Generateur() {
        alea = new SecureRandom();
    }

    /**
     * Assemble l'alphabet de travail à partir des jeux choisis.
     *
     * @param jeux           les jeux de caractères retenus
     * @param exclureAmbigus true pour retirer 0, O, l et 1
     * @return l'alphabet, éventuellement vide
     */
    private String construireAlphabet(List<JeuDeCaracteres> jeux, boolean exclureAmbigus) {
        if (jeux == null || jeux.isEmpty()) {
            return "";
        }

        StringBuilder construction = new StringBuilder();
        for (JeuDeCaracteres jeu : jeux) {
            construction.append(jeu.caracteres());
        }
        String alphabet = construction.toString();

        if (exclureAmbigus) {
            for (int i = 0; i < AMBIGUS.length(); i++) {
                alphabet = alphabet.replace(String.valueOf(AMBIGUS.charAt(i)), "");
            }
        }
        return alphabet;
    }

    /**
     * Tire un mot de passe au hasard.
     *
     * @param jeux           les jeux de caractères retenus
     * @param longueur       le nombre de caractères voulu
     * @param exclureAmbigus true pour retirer 0, O, l et 1
     * @return le mot de passe, ou une chaîne vide si aucun jeu n'est retenu
     */
    public String generer(List<JeuDeCaracteres> jeux, int longueur, boolean exclureAmbigus) {
        String alphabet = construireAlphabet(jeux, exclureAmbigus);
        if (alphabet.isEmpty() || longueur <= 0) {
            return "";
        }

        StringBuilder resultat = new StringBuilder();
        for (int i = 0; i < longueur; i++) {
            int indice = alea.nextInt(alphabet.length());
            resultat.append(alphabet.charAt(indice));
        }
        return resultat.toString();
    }

    /**
     * Calcule l'entropie d'un mot de passe tiré dans ces conditions,
     * c'est-à-dire longueur * log2(taille de l'alphabet).
     *
     * @param jeux           les jeux de caractères retenus
     * @param longueur       le nombre de caractères voulu
     * @param exclureAmbigus true pour retirer 0, O, l et 1
     * @return l'entropie en bits, 0 si aucun jeu n'est retenu
     */
    public double entropie(List<JeuDeCaracteres> jeux, int longueur, boolean exclureAmbigus) {
        String alphabet = construireAlphabet(jeux, exclureAmbigus);
        if (alphabet.isEmpty() || longueur <= 0) {
            return 0;
        }
        return longueur * (Math.log(alphabet.length()) / Math.log(2));
    }
}
