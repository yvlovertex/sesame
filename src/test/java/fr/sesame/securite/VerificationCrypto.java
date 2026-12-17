package fr.sesame.securite;

import fr.sesame.securite.Crypto;

/**
 * Vérification manuelle de la classe {@link Crypto}, à lancer depuis l'IDE.
 *
 * Ce n'est pas un test JUnit : Maven ne l'exécute pas avec {@code mvnw test}.
 * Les tests automatiques sont dans {@link CryptoTest}.
 * Le programme affiche ses résultats, qu'il faut vérifier à l'œil.
 */
public class VerificationCrypto {

    /**
     * Chiffre le même texte avec deux clés dérivées du même mot de passe,
     * mais avec deux sels différents, puis déchiffre le premier résultat.
     *
     * Résultat attendu dans la console :
     * <ul>
     *   <li>deux textes chiffrés différents, car chaque sel donne une clé différente ;</li>
     *   <li>puis le texte de départ, {@code test}, retrouvé par le déchiffrement.</li>
     * </ul>
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {

        try {

            Crypto c = new Crypto("test", Crypto.generateSalt());
            Crypto c2 = new Crypto("test", Crypto.generateSalt());
            String crypte1 = c.encrypt("test");
            String crypte2 = c2.encrypt("test");
            String decrypte = c.decrypt(crypte1);

            System.out.println(crypte1);
            System.out.println(crypte2);

            System.out.println(decrypte);
        } catch (Exception e) {
            System.err.println(e);
        }

    }
};
