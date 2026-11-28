package com.emsi.passwordmanager.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de la politique de sécurité des mots de passe (F10).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
class PasswordPolicyServiceTest {

    private PasswordPolicyService policyService;

    @BeforeEach
    void setUp() {
        policyService = new PasswordPolicyService(null, null);
    }

    @Test
    @DisplayName("Validation d'un mot de passe conforme aux règles")
    void testValidPassword() {
        assertDoesNotThrow(() -> policyService.validatePasswordPolicy("Passw0rd#Secur3"));
    }

    @Test
    @DisplayName("Rejet des mots de passe trop courts")
    void testTooShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> policyService.validatePasswordPolicy("Ab1!"));
    }

    @Test
    @DisplayName("Rejet des mots de passe du dictionnaire commun")
    void testCommonPasswordRejection() {
        assertThrows(IllegalArgumentException.class, () -> policyService.validatePasswordPolicy("password"));
        assertThrows(IllegalArgumentException.class, () -> policyService.validatePasswordPolicy("12345678"));
    }

    @Test
    @DisplayName("Rejet si manque de diversité (chiffre, majuscule, caractère spécial)")
    void testMissingCharacterClasses() {
        // Sans majuscule
        assertThrows(IllegalArgumentException.class, () -> policyService.validatePasswordPolicy("lowercase123!"));
        // Sans chiffre
        assertThrows(IllegalArgumentException.class, () -> policyService.validatePasswordPolicy("LowercaseWithoutDigits!"));
        // Sans caractère spécial
        assertThrows(IllegalArgumentException.class, () -> policyService.validatePasswordPolicy("Passw0rdWithoutSpecial"));
    }
}

