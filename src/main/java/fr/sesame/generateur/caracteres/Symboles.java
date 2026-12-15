package fr.sesame.generateur.caracteres;

/**
 * Jeu de caractères des symboles de ponctuation.
 * Stratégie concrète du patron Stratégie (voir {@link JeuDeCaracteres}).
 *
 * @author Julyan KLEIN
 */
public class Symboles implements JeuDeCaracteres {

    /**
     * Construit le jeu des symboles de ponctuation.
     */
    public Symboles() {
    }

    /**
     * {@inheritDoc}
     *
     * @return les symboles de ponctuation acceptés
     */
    @Override
    public String caracteres() {
        return "!@#$%^&*()-_=+[]{}";
    }

    /**
     * {@inheritDoc}
     *
     * @return « Symboles »
     */
    @Override
    public String nom() {
        return "Symboles";
    }
}
