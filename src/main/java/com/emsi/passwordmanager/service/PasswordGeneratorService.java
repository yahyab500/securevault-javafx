package com.emsi.passwordmanager.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Générateur de mots de passe forts paramétrable (F8).
 * Utilise un générateur cryptographiquement sûr (SecureRandom).
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class PasswordGeneratorService {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?/";
    private static final String AMBIGUOUS = "il1Lo0O";

    private final SecureRandom secureRandom;

    public PasswordGeneratorService() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Génère un mot de passe aléatoire hautement sécurisé selon les critères choisis.
     */
    public String generatePassword(int length, boolean useUpper, boolean useLower, 
                                   boolean useDigits, boolean useSymbols, boolean excludeAmbiguous) {
        if (length < 4) {
            length = 4;
        }

        StringBuilder pool = new StringBuilder();
        List<Character> mandatoryChars = new ArrayList<>();

        String lower = excludeAmbiguous ? removeAmbiguous(LOWERCASE) : LOWERCASE;
        String upper = excludeAmbiguous ? removeAmbiguous(UPPERCASE) : UPPERCASE;
        String digits = excludeAmbiguous ? removeAmbiguous(DIGITS) : DIGITS;
        String symbols = SYMBOLS;

        if (useLower) {
            pool.append(lower);
            mandatoryChars.add(lower.charAt(secureRandom.nextInt(lower.length())));
        }
        if (useUpper) {
            pool.append(upper);
            mandatoryChars.add(upper.charAt(secureRandom.nextInt(upper.length())));
        }
        if (useDigits) {
            pool.append(digits);
            mandatoryChars.add(digits.charAt(secureRandom.nextInt(digits.length())));
        }
        if (useSymbols) {
            pool.append(symbols);
            mandatoryChars.add(symbols.charAt(secureRandom.nextInt(symbols.length())));
        }

        // Si aucun jeu sélectionné, repli automatique sur minuscules + chiffres
        if (pool.length() == 0) {
            pool.append(lower).append(digits);
            mandatoryChars.add(lower.charAt(secureRandom.nextInt(lower.length())));
            mandatoryChars.add(digits.charAt(secureRandom.nextInt(digits.length())));
        }

        List<Character> passwordChars = new ArrayList<>(mandatoryChars);

        // Compléter jusqu'à la longueur souhaitée
        while (passwordChars.size() < length) {
            int index = secureRandom.nextInt(pool.length());
            passwordChars.add(pool.charAt(index));
        }

        // Mélanger aléatoirement pour éviter que les caractères obligatoires soient toujours au début
        Collections.shuffle(passwordChars, secureRandom);

        StringBuilder result = new StringBuilder();
        for (char c : passwordChars) {
            result.append(c);
        }

        return result.toString();
    }

    private String removeAmbiguous(String source) {
        StringBuilder sb = new StringBuilder();
        for (char c : source.toCharArray()) {
            if (AMBIGUOUS.indexOf(c) < 0) {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}

