package fr.sesame.generateur.caracteres;

/**
 * Un jeu de caractères dans lequel le {@link fr.sesame.generateur.Generateur}
 * peut piocher (majuscules, chiffres, symboles...).
 *
 * C'est l'interface « stratégie » du patron Stratégie : le générateur ne
 * manipule que cette interface, sans connaître les classes concrètes. Pour
 * ajouter un nouveau jeu (par exemple les lettres accentuées), il suffit
 * d'écrire une nouvelle classe qui l'implémente, sans toucher au générateur.
 *
 * @author Julyan KLEIN
 */
public interface JeuDeCaracteres {

    /**
     * Renvoie les caractères de ce jeu.
     *
     * @return une chaîne contenant chaque caractère une seule fois
     */
    String caracteres();

    /**
     * Renvoie le nom du jeu, tel qu'il est affiché à l'utilisateur.
     *
     * @return le nom, par exemple « Chiffres »
     */
    String nom();
}
