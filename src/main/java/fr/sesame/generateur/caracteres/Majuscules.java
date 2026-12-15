package fr.sesame.generateur.caracteres;

/**
 * Jeu de caractères des lettres majuscules non accentuées.
 * Stratégie concrète du patron Stratégie (voir {@link JeuDeCaracteres}).
 *
 * @author Julyan KLEIN
 */
public class Majuscules implements JeuDeCaracteres {

    /**
     * Construit le jeu des lettres majuscules non accentuées.
     */
    public Majuscules() {
    }

    /**
     * {@inheritDoc}
     *
     * @return les 26 lettres majuscules
     */
    @Override
    public String caracteres() {
        return "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    }

    /**
     * {@inheritDoc}
     *
     * @return « Majuscules »
     */
    @Override
    public String nom() {
        return "Majuscules";
    }
}
