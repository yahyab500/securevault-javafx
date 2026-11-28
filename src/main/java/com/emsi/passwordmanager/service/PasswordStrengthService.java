package com.emsi.passwordmanager.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Analyseur de la force d'un mot de passe (F9).
 * Évalue la longueur, l'entropie de Shannon, les répétitions et les dictionnaires courants.
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class PasswordStrengthService {

    public enum StrengthLevel {
        TRES_FAIBLE("#e74c3c", "Très faible"),
        FAIBLE("#e67e22", "Faible"),
        MOYEN("#f1c40f", "Moyen"),
        FORT("#2ecc71", "Fort"),
        TRES_FORT("#27ae60", "Très fort");

        private final String colorHex;
        private final String label;

        StrengthLevel(String colorHex, String label) {
            this.colorHex = colorHex;
            this.label = label;
        }

        public String getColorHex() {
            return colorHex;
        }

        public String getLabel() {
            return label;
        }
    }

    public static class AnalysisResult {
        private final int score;                // Score de 0 à 100
        private final double entropyBits;       // Entropie en bits
        private final StrengthLevel level;
        private final List<String> suggestions;

        public AnalysisResult(int score, double entropyBits, StrengthLevel level, List<String> suggestions) {
            this.score = score;
            this.entropyBits = entropyBits;
            this.level = level;
            this.suggestions = suggestions;
        }

        public int getScore() {
            return score;
        }

        public double getEntropyBits() {
            return entropyBits;
        }

        public StrengthLevel getLevel() {
            return level;
        }

        public List<String> getSuggestions() {
            return suggestions;
        }
    }

    private static final Set<String> COMMON_WORDS = new HashSet<>(Arrays.asList(
            "password", "123456", "qwerty", "admin", "welcome", "azerty", "emsi", "maroc", "casablanca"
    ));

    /**
     * Analyse complète de la force du mot de passe.
     */
    public AnalysisResult analyze(String password) {
        if (password == null || password.isEmpty()) {
            return new AnalysisResult(0, 0, StrengthLevel.TRES_FAIBLE, List.of("Le mot de passe est vide."));
        }

        List<String> suggestions = new ArrayList<>();
        int poolSize = 0;

        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()-_=+[]{}|;:,.<>?/`~".indexOf(ch) >= 0);

        if (hasLower) poolSize += 26;
        if (hasUpper) poolSize += 26;
        if (hasDigit) poolSize += 10;
        if (hasSpecial) poolSize += 32;

        if (poolSize == 0) poolSize = 10;

        // Calcul de l'entropie de Shannon : E = L * log2(poolSize)
        double entropyBits = password.length() * (Math.log(poolSize) / Math.log(2));

        int score = 0;

        // 1. Évaluation dynamique et progressive de la longueur (jusqu'à 52 points)
        int len = password.length();
        if (len >= 32) score += 52;
        else if (len >= 24) score += 46 + (int)((len - 24) * 0.75);
        else if (len >= 16) score += 34 + (int)((len - 16) * 1.5);
        else if (len >= 12) score += 22 + (int)((len - 12) * 3.0);
        else if (len >= 8) score += 10 + (int)((len - 8) * 3.0);
        else {
            score += Math.max(0, len);
            suggestions.add("Augmentez la longueur (au moins 12 caractères recommandés).");
        }

        // 2. Évaluation diversité des caractères (jusqu'à 40 points, 10 par classe)
        int diversity = 0;
        if (hasLower) diversity++;
        else suggestions.add("Ajoutez des lettres minuscules.");

        if (hasUpper) diversity++;
        else suggestions.add("Ajoutez des lettres majuscules.");

        if (hasDigit) diversity++;
        else suggestions.add("Ajoutez des chiffres.");

        if (hasSpecial) diversity++;
        else suggestions.add("Ajoutez des caractères spéciaux.");

        score += (diversity * 10);

        // 3. Bonus d'entropie réelle de Shannon (jusqu'à 8 points)
        if (entropyBits >= 100) score += 8;
        else if (entropyBits >= 80) score += 5;
        else if (entropyBits >= 60) score += 3;

        // 4. Détection de répétitions simples
        if (hasRepeatedCharacters(password)) {
            score -= 15;
            suggestions.add("Évitez de répéter consécutivement les mêmes caractères.");
        }

        // 5. Vérification dictionnaire courant
        String lower = password.toLowerCase();
        for (String word : COMMON_WORDS) {
            if (lower.contains(word)) {
                score -= 25;
                suggestions.add("Ne pas utiliser de mots communs ou évidents ('" + word + "').");
                break;
            }
        }

        // Normalisation score entre 0 et 100
        score = Math.max(0, Math.min(100, score));

        StrengthLevel level;
        if (score < 25) level = StrengthLevel.TRES_FAIBLE;
        else if (score < 50) level = StrengthLevel.FAIBLE;
        else if (score < 70) level = StrengthLevel.MOYEN;
        else if (score < 85) level = StrengthLevel.FORT;
        else level = StrengthLevel.TRES_FORT;

        return new AnalysisResult(score, Math.round(entropyBits * 100.0) / 100.0, level, suggestions);
    }

    private boolean hasRepeatedCharacters(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && password.charAt(i) == password.charAt(i + 2)) {
                return true;
            }
        }
        return false;
    }
}

