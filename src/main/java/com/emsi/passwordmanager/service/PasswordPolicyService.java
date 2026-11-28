package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.Credential;
import com.emsi.passwordmanager.repository.CredentialRepository;
import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service de politique de mots de passe et règles métier (F10).
 * Implémente :
 * 1. Refus des mots de passe faibles.
 * 2. Détection et interdiction des doublons dans le coffre.
 * 3. Calcul de la date d'expiration après N jours.
 *
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class PasswordPolicyService {

    public static final int DEFAULT_EXPIRATION_DAYS = 90;
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final Set<String> COMMON_PASSWORDS = new HashSet<>(Arrays.asList(
            "123456", "password", "12345678", "qwerty", "123456789", "12345", "1234",
            "111111", "1234567", "dragon", "welcome", "ninja", "admin", "admin123",
            "azerty", "motdepasse", "emsi2026", "passer123"
    ));

    private final CredentialRepository credentialRepository;
    private final CryptoService cryptoService;

    public PasswordPolicyService() {
        this.credentialRepository = new CredentialRepository();
        this.cryptoService = new CryptoService();
    }

    public PasswordPolicyService(CredentialRepository credentialRepository, CryptoService cryptoService) {
        this.credentialRepository = credentialRepository;
        this.cryptoService = cryptoService;
    }

    /**
     * Valide la conformité du mot de passe avec la politique de sécurité (F10).
     * Lance une IllegalArgumentException explicite si le mot de passe est invalide.
     */
    public void validatePasswordPolicy(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("La politique exige au moins " + MIN_PASSWORD_LENGTH + " caractères.");
        }

        if (COMMON_PASSWORDS.contains(password.toLowerCase().trim())) {
            throw new IllegalArgumentException("Ce mot de passe fait partie d'une liste connue de mots de passe trop faibles.");
        }

        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()-_=+[]{}|;:,.<>?/".indexOf(ch) >= 0);

        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit comporter au moins : 1 majuscule, 1 minuscule, 1 chiffre et 1 caractère spécial.");
        }
    }

    /**
     * Vérifie si ce mot de passe est déjà utilisé dans une autre entrée du coffre de l'utilisateur (F10 - Interdiction des doublons).
     */
    public void ensureNoDuplicatePassword(String newPlainSecret, Long userId, Long currentCredentialId) {
        if (newPlainSecret == null || newPlainSecret.isEmpty() || userId == null) {
            return;
        }

        SecretKey key = UserSession.getInstance().getDerivedKey();
        if (key == null) {
            throw new IllegalStateException("Aucune session active avec clé de déchiffrement.");
        }

        List<Credential> userCredentials = credentialRepository.findByUserId(userId);
        for (Credential cred : userCredentials) {
            // Ignorer l'entrée en cours de modification
            if (currentCredentialId != null && cred.getId().equals(currentCredentialId)) {
                continue;
            }

            try {
                String existingPlain = cryptoService.decrypt(cred.getEncryptedSecret(), key);
                if (newPlainSecret.equals(existingPlain)) {
                    throw new IllegalArgumentException(
                            "Règle métier (F10) : Vous réutilisez déjà ce mot de passe pour l'entrée '" + cred.getTitle() + "'. Les doublons sont interdits !");
                }
            } catch (Exception e) {
                // Ignore les erreurs de déchiffrement sur d'autres clés éventuelles
            }
        }
    }

    /**
     * Calcule la date d'expiration après N jours (F10).
     */
    public LocalDateTime calculateExpirationDate(int days) {
        int duration = days > 0 ? days : DEFAULT_EXPIRATION_DAYS;
        return LocalDateTime.now().plusDays(duration);
    }
}

