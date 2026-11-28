package com.emsi.passwordmanager.service;

import org.mindrot.jbcrypt.BCrypt;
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
import java.security.spec.KeySpec;
import java.util.Base64;

/**
 * Moteur cryptographique de l'application (F1 Authentification, F3 Chiffrement AES-GCM).
 * Respecte les exigences strictes de sécurité du cours :
 * - Chiffrement authentifié AES-256-GCM.
 * - IV (vecteur d'initialisation) de 96 bits (12 octets) unique par entrée généré avec SecureRandom.
 * - Dérivation de clé PBKDF2WithHmacSHA256 (100 000 itérations) à partir du mot de passe maître.
 * - Hachage BCrypt (log_rounds = 12) pour l'authentification.
 * - Aucun mot de passe ni clé en clair dans le code ou en base.
 *
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
public class CryptoService {

    private static final String ENCRYPTION_ALGORITHM = "AES/GCM/NoPadding";
    private static final String KDF_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int AES_KEY_SIZE = 256;      // Taille de la clé en bits
    private static final int GCM_IV_LENGTH = 12;     // 12 octets recommandés pour GCM
    private static final int GCM_TAG_LENGTH = 128;   // Tag d'authentification 128 bits
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int BCRYPT_LOG_ROUNDS = 12;

    private final SecureRandom secureRandom;

    public CryptoService() {
        this.secureRandom = new SecureRandom();
    }

    // =========================================================================
    // 1. Authentification : Hachage BCrypt (F1)
    // =========================================================================

    /**
     * Hache le mot de passe maître avec BCrypt et un sel aléatoire fort.
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut être vide.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_LOG_ROUNDS, secureRandom));
    }

    /**
     * Vérifie la concordance entre un mot de passe soumis et le hash BCrypt stocké.
     */
    public boolean checkPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    // =========================================================================
    // 2. Dérivation de Clé : PBKDF2 (F3)
    // =========================================================================

    /**
     * Génère un sel cryptographique aléatoire de 16 octets (128 bits).
     */
    public String generateCryptoSalt() {
        byte[] salt = new byte[16];
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Dérive une clé symétrique AES-256 à partir du mot de passe maître et du sel.
     */
    public SecretKey deriveKey(char[] masterPassword, String saltBase64) {
        if (masterPassword == null || masterPassword.length == 0) {
            throw new IllegalArgumentException("Le mot de passe maître est obligatoire pour dériver la clé.");
        }
        if (saltBase64 == null || saltBase64.isBlank()) {
            throw new IllegalArgumentException("Le sel cryptographique est obligatoire.");
        }

        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGORITHM);
            KeySpec spec = new PBEKeySpec(masterPassword, salt, PBKDF2_ITERATIONS, AES_KEY_SIZE);
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, "AES");
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new SecurityException("Échec de la dérivation de clé : " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // 3. Chiffrement & Déchiffrement AES-GCM (F3)
    // =========================================================================

    /**
     * Chiffre une chaîne en AES-256-GCM.
     * Génère un vecteur d'initialisation (IV) unique de 12 octets pour CHAQUE appel.
     * Retourne : Base64(IV + CipherText + Tag).
     */
    public String encrypt(String plainText, SecretKey key) {
        if (plainText == null) {
            plainText = "";
        }
        if (key == null) {
            throw new IllegalArgumentException("La clé de chiffrement est requise.");
        }

        try {
            // 1. Génération d'un IV unique
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);

            // 2. Initialisation du Cipher AES/GCM/NoPadding
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, parameterSpec);

            // 3. Chiffrement des données
            byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] cipherText = cipher.doFinal(plainBytes);

            // 4. Concaténation : IV (12 octets) + CipherText
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + cipherText.length);
            byteBuffer.put(iv);
            byteBuffer.put(cipherText);

            return Base64.getEncoder().encodeToString(byteBuffer.array());
        } catch (Exception e) {
            throw new SecurityException("Erreur de chiffrement AES-GCM : " + e.getMessage(), e);
        }
    }

    /**
     * Déchiffre une chaîne chiffrée au format Base64(IV + CipherText + Tag).
     * En cas d'altération, AES-GCM lève automatiquement une exception d'intégrité.
     */
    public String decrypt(String base64EncryptedData, SecretKey key) {
        if (base64EncryptedData == null || base64EncryptedData.isBlank()) {
            return "";
        }
        if (key == null) {
            throw new IllegalArgumentException("La clé de déchiffrement est requise.");
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(base64EncryptedData);
            if (decoded.length < GCM_IV_LENGTH) {
                throw new IllegalArgumentException("Données chiffrées corrompues ou incomplètes.");
            }

            ByteBuffer byteBuffer = ByteBuffer.wrap(decoded);

            // Extraction du vecteur d'initialisation
            byte[] iv = new byte[GCM_IV_LENGTH];
            byteBuffer.get(iv);

            // Extraction du texte chiffré et du tag
            byte[] cipherText = new byte[byteBuffer.remaining()];
            byteBuffer.get(cipherText);

            // Déchiffrement et vérification d'intégrité GCM
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, parameterSpec);

            byte[] plainBytes = cipher.doFinal(cipherText);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new SecurityException("Échec du déchiffrement : clé invalide ou données altérées.", e);
        }
    }
}

