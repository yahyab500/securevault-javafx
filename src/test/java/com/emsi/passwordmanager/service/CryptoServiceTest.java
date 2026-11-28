package com.emsi.passwordmanager.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import javax.crypto.SecretKey;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du moteur cryptographique (F1, F3).
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
class CryptoServiceTest {

    private CryptoService cryptoService;

    @BeforeEach
    void setUp() {
        cryptoService = new CryptoService();
    }

    @Test
    @DisplayName("Hachage et vérification de mot de passe BCrypt")
    void testBCryptHashing() {
        String password = "MonSuperMotDePasse@2026";
        String hashed = cryptoService.hashPassword(password);

        assertNotNull(hashed);
        assertNotEquals(password, hashed);
        assertTrue(cryptoService.checkPassword(password, hashed));
        assertFalse(cryptoService.checkPassword("MauvaisMotDePasse", hashed));
    }

    @Test
    @DisplayName("Chiffrement et déchiffrement symétrique AES-256-GCM")
    void testAesGcmEncryptDecrypt() {
        String masterPassword = "MasterPasswordSecure#99";
        String salt = cryptoService.generateCryptoSalt();
        SecretKey key = cryptoService.deriveKey(masterPassword.toCharArray(), salt);

        String secretOriginal = "CléAPI_Secrète_Stripe_sk_test_998877";

        String encrypted = cryptoService.encrypt(secretOriginal, key);
        assertNotNull(encrypted);
        assertNotEquals(secretOriginal, encrypted);

        String decrypted = cryptoService.decrypt(encrypted, key);
        assertEquals(secretOriginal, decrypted);
    }

    @Test
    @DisplayName("Unicité du vecteur d'initialisation (IV) pour un même texte en clair")
    void testUniqueInitializationVector() {
        String masterPassword = "TestPassword#123";
        String salt = cryptoService.generateCryptoSalt();
        SecretKey key = cryptoService.deriveKey(masterPassword.toCharArray(), salt);

        String secret = "MonSecretUnique";

        String encrypted1 = cryptoService.encrypt(secret, key);
        String encrypted2 = cryptoService.encrypt(secret, key);

        // Deux chiffrements du même mot de passe doivent donner deux ciphertexts différents (car IV aléatoire)
        assertNotEquals(encrypted1, encrypted2);

        // Mais les deux se déchiffrent avec le même résultat
        assertEquals(secret, cryptoService.decrypt(encrypted1, key));
        assertEquals(secret, cryptoService.decrypt(encrypted2, key));
    }

    @Test
    @DisplayName("Détection d'altération et intégrité AES-GCM (AEAD)")
    void testTamperResistance() {
        String masterPassword = "Password#Secure1";
        String salt = cryptoService.generateCryptoSalt();
        SecretKey key = cryptoService.deriveKey(masterPassword.toCharArray(), salt);

        String encrypted = cryptoService.encrypt("DonnéeConfidentielle", key);

        // Altération d'un caractère du texte chiffré en Base64
        char alteredChar = encrypted.charAt(encrypted.length() - 2) == 'A' ? 'B' : 'A';
        String tampered = encrypted.substring(0, encrypted.length() - 2) + alteredChar + encrypted.substring(encrypted.length() - 1);

        // AES-GCM doit rejeter la donnée altérée
        assertThrows(SecurityException.class, () -> cryptoService.decrypt(tampered, key));
    }
}

