package fr.sesame.generateur.caracteres;

/**
 * Jeu de caractères des chiffres.
 * Stratégie concrète du patron Stratégie (voir {@link JeuDeCaracteres}).
 *
 * @author Julyan KLEIN
 */
public class Chiffres implements JeuDeCaracteres {

    /**
     * Construit le jeu des chiffres.
     */
    public Chiffres() {
    }

    /**
     * {@inheritDoc}
     *
     * @return les chiffres de 0 à 9
     */
    @Override
    public String caracteres() {
        return "0123456789";
    }

    /**
     * {@inheritDoc}
     *
     * @return « Chiffres »
     */
    @Override
    public String nom() {
        return "Chiffres";
    }
}
