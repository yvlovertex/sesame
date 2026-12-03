package fr.sesame.securite;

import fr.sesame.securite.Crypto;

public class CryptoTest {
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
