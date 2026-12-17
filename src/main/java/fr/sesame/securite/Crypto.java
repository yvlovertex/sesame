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

/**
 * Chiffrement des mots de passe du coffre en AES-256-GCM,
 * avec une clé dérivée du mot de passe maître par PBKDF2.
 *
 * @author Pierre PUGET
 */
public class Crypto {

    // --- Chiffrement ---
    /** Algorithme de la clé. */
    private static final String KEY_ALGORITHM = "AES";
    /** Algorithme de chiffrement, avec son mode et son remplissage. */
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    /** Taille de la clé. */
    private static final int KEY_SIZE = 256;        // bits
    /** Taille du vecteur d'initialisation, en octets. */
    private static final int IV_LENGTH_BYTE = 12;   // 96 bits recommandés pour GCM
    /** Taille du tag d'authentification GCM. */
    private static final int TAG_LENGTH_BIT = 128;  // tag d'authentification, en bits

    // --- Dérivation de clé ---
    /** Algorithme de dérivation de la clé à partir du mot de passe. */
    private static final String KDF_ALGORITHM = "PBKDF2WithHmacSHA256";
    /** Nombre de tours de PBKDF2 : plus il est grand, plus une attaque par force brute est lente. */
    private static final int ITERATIONS = 600_000;
    /** Taille du sel, en octets. */
    private static final int SALT_LENGTH_BYTE = 16;

    // --- Champs d'instance ---
    /** Clé AES dérivée du mot de passe maître. */
    private final SecretKey key;
    /** Source d'aléa cryptographique pour les vecteurs d'initialisation. */
    private final SecureRandom random;

    /**
     * Dérive la clé AES à partir du mot de passe maître et du sel.
     *
     * @param mdp le mot de passe maître
     * @param sel le sel du coffre
     * @throws NoSuchAlgorithmException si PBKDF2 n'est pas disponible
     * @throws InvalidKeySpecException  si les paramètres de dérivation sont refusés
     */
    public Crypto(String mdp, byte[] sel)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        this.key = derivKey(mdp, sel);
        this.random = new SecureRandom();
    }

    /**
     * Génère un sel aléatoire de 16 octets.
     *
     * @return le sel
     */
    public static byte[] generateSalt() {
        byte[] sel = new byte[SALT_LENGTH_BYTE];
        new SecureRandom().nextBytes(sel);
        return sel;
    }

    /**
     * Transforme le mot de passe maître en clé AES avec PBKDF2.
     *
     * @param mdp le mot de passe maître
     * @param sel le sel du coffre
     * @return la clé AES de 256 bits
     * @throws NoSuchAlgorithmException si PBKDF2 n'est pas disponible
     * @throws InvalidKeySpecException  si les paramètres de dérivation sont refusés
     */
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

    /**
     * Chiffre un texte avec AES-GCM et un vecteur d'initialisation aléatoire.
     *
     * @param plainText le texte en clair
     * @return le vecteur d'initialisation suivi du chiffré, en base64
     * @throws Exception si le chiffrement échoue
     */
    public String encrypt(String plainText) throws Exception {
        byte[] iv = new byte[IV_LENGTH_BYTE];
        random.nextBytes(iv);
        GCMParameterSpec parametre = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        Cipher chiffreur = Cipher.getInstance(ALGORITHM);
        chiffreur.init(Cipher.ENCRYPT_MODE, this.key, parametre);
        byte[] clairBytes = plainText.getBytes(StandardCharsets.UTF_8); // on encode le text en UTF8 et on stock ses octes dans un tableau
        byte[] chiffre = chiffreur.doFinal(clairBytes);    
        ByteBuffer buff = ByteBuffer.allocate(iv.length + chiffre.length);
        buff.put(iv);
        buff.put(chiffre);

        return Base64.getEncoder().encodeToString(buff.array());
    }

    /**
     * Déchiffre un texte produit par {@link #encrypt(String)}.
     *
     * @param encryptedBase64 le vecteur d'initialisation suivi du chiffré, en base64
     * @return le texte en clair
     * @throws Exception si la clé n'est pas la bonne ou si la donnée a été modifiée
     */
    public String decrypt(String encryptedBase64) throws Exception {
        byte[] tout = Base64.getDecoder().decode(encryptedBase64);

        if (tout.length < IV_LENGTH_BYTE + TAG_LENGTH_BIT / 8) {
            throw new IllegalArgumentException("Donnée chiffrée invalide ou tronquée");
        }

        byte[] iv = Arrays.copyOfRange(tout, 0, IV_LENGTH_BYTE);
        byte[] chiffre = Arrays.copyOfRange(tout, IV_LENGTH_BYTE, tout.length);

        GCMParameterSpec parametre = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        Cipher chiffreur = Cipher.getInstance(ALGORITHM);
        chiffreur.init(Cipher.DECRYPT_MODE, this.key, parametre);

        byte[] clairBytes = chiffreur.doFinal(chiffre);

        return new String(clairBytes, StandardCharsets.UTF_8);
    }
}