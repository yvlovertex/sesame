package fr.sesame.generateur.caracteres;

/**
 * Jeu de caractères des lettres minuscules non accentuées.
 * Stratégie concrète du patron Stratégie (voir {@link JeuDeCaracteres}).
 *
 * @author Julyan KLEIN
 */
public class Minuscules implements JeuDeCaracteres {

    /**
     * Construit le jeu des lettres minuscules non accentuées.
     */
    public Minuscules() {
    }

    /**
     * {@inheritDoc}
     *
     * @return les 26 lettres minuscules
     */
    @Override
    public String caracteres() {
        return "abcdefghijklmnopqrstuvwxyz";
    }

    /**
     * {@inheritDoc}
     *
     * @return « Minuscules »
     */
    @Override
    public String nom() {
        return "Minuscules";
    }
}
