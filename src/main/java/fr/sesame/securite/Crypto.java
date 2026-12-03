package fr.sesame.securite;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;


public class Crypto {

    // --- Chiffrement ---
    private static final String KEY_ALGORITHM = "AES";
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int KEY_SIZE = 256;        // bits
    private static final int IV_LENGTH_BYTE = 12;   // 96 bits recommandés pour GCM
    private static final int TAG_LENGTH_BIT = 128;  // tag d'authentification, en bits

    // --- Dérivation de clé ---
    private static final String KDF_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_LENGTH_BYTE = 16;

    // --- Champs d'instance ---
    private final SecretKey key;
    private final SecureRandom random;


    public Crypto(String mdp, byte[] sel)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        this.key = derivKey(mdp, sel);
        this.random = new SecureRandom();
    }


    public static byte[] generateSalt() {
        byte[] sel = new byte[SALT_LENGTH_BYTE];
        new SecureRandom().nextBytes(sel);
        return sel;
    }

    private static SecretKey derivKey(String mdp, byte[] sel)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(mdp.toCharArray(), sel, ITERATIONS, KEY_SIZE);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGORITHM);
            SecretKey key = factory.generateSecret(spec);   // ca peut etre un peu lent vu qu'il y a 600000 itérations a faire, et c'est elle qui lève l'exeption InvalidKeySpecException
            byte[] key_brute = key.getEncoded();            // pour avoir la convertion en byte
            SecretKey k = new SecretKeySpec(key_brute, KEY_ALGORITHM);
            return k;
        } finally {
            spec.clearPassword(); // écrase le mdp que la spec a recopier en interne
        }
    }


    public String encrypt(String plainText) throws Exception {
        byte[] iv = new byte[IV_LENGTH_BYTE];
        random.nextBytes(iv);
        GCMParameterSpec parametre = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        Cipher ci = Cipher.getInstance(ALGORITHM);
        ci.init(Cipher.ENCRYPT_MODE, this.key, parametre);
        byte[] clairBytes = plainText.getBytes(StandardCharsets.UTF_8); // on encode le text en UTF8 et on stock ses octes dans un tableau
        byte[] chiffre = ci.doFinal(clairBytes);    
        ByteBuffer buff = ByteBuffer.allocate(iv.length + chiffre.length);
        Base64.Encoder b = Base64.getEncoder();
        buff.put(iv);
        buff.put(chiffre);

        return Base64.getEncoder().encodeToString(buff.array());
    }


        public String decrypt(String encryptedBase64) throws Exception {
        byte[] tout = Base64.getDecoder().decode(encryptedBase64);

        if (tout.length < IV_LENGTH_BYTE + TAG_LENGTH_BIT / 8) {
            throw new IllegalArgumentException("Donnée chiffrée invalide ou tronquée");
        }

        byte[] iv = Arrays.copyOfRange(tout, 0, IV_LENGTH_BYTE);
        byte[] chiffre = Arrays.copyOfRange(tout, IV_LENGTH_BYTE, tout.length);

        GCMParameterSpec parametre = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        Cipher ci = Cipher.getInstance(ALGORITHM);
        ci.init(Cipher.DECRYPT_MODE, this.key, parametre);

        byte[] clairBytes = ci.doFinal(chiffre);

        return new String(clairBytes, StandardCharsets.UTF_8);
    }
}