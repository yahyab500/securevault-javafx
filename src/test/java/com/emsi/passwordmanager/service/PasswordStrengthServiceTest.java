package com.emsi.passwordmanager.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de l'analyseur de force et d'entropie (F9).
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
class PasswordStrengthServiceTest {

    private PasswordStrengthService strengthService;

    @BeforeEach
    void setUp() {
        strengthService = new PasswordStrengthService();
    }

    @Test
    @DisplayName("Analyse d'un mot de passe très fort")
    void testStrongPassword() {
        PasswordStrengthService.AnalysisResult result = strengthService.analyze("K9#vL@pQ2!wZx98$mN");
        assertTrue(result.getScore() >= 80);
        assertTrue(result.getEntropyBits() > 60);
        assertTrue(result.getLevel() == PasswordStrengthService.StrengthLevel.FORT ||
                   result.getLevel() == PasswordStrengthService.StrengthLevel.TRES_FORT);
    }

    @Test
    @DisplayName("Analyse d'un mot de passe faible")
    void testWeakPassword() {
        PasswordStrengthService.AnalysisResult result = strengthService.analyze("azerty");
        assertTrue(result.getScore() < 50);
        assertFalse(result.getSuggestions().isEmpty());
    }

    @Test
    @DisplayName("Pénalité sur les répétitions de caractères")
    void testRepeatedCharactersPenalty() {
        PasswordStrengthService.AnalysisResult resultNormal = strengthService.analyze("Abcd123!Efgh");
        PasswordStrengthService.AnalysisResult resultRepeated = strengthService.analyze("Abcd123!Eaaa");

        assertTrue(resultRepeated.getScore() < resultNormal.getScore());
    }
}

