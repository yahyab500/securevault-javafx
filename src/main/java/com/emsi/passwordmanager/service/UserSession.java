package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.Role;
import com.emsi.passwordmanager.model.User;
import javax.crypto.SecretKey;
import java.time.LocalDateTime;

/**
 * Gestionnaire de session en mémoire volatile.
 * Conserve l'utilisateur authentifié et sa clé maîtresse dérivée (temporaire).
 * Règle de sécurité : La clé n'est jamais écrite sur disque, et est réinitialisée à la déconnexion.
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
public class UserSession {

    private static UserSession instance;

    private User currentUser;
    private SecretKey derivedKey;
    private LocalDateTime loginTime;
    private LocalDateTime lastActivityTime;

    private UserSession() {
    }

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    /**
     * Initialise une session après authentification réussie.
     */
    public void startSession(User user, SecretKey key) {
        this.currentUser = user;
        this.derivedKey = key;
        this.loginTime = LocalDateTime.now();
        this.lastActivityTime = LocalDateTime.now();
    }

    /**
     * Met à jour le timestamp de dernière activité (pour détection d'inactivité).
     */
    public void updateActivity() {
        this.lastActivityTime = LocalDateTime.now();
    }

    /**
     * Vérifie si la session est inactive depuis plus de timeoutMinutes (Version 2).
     */
    public boolean isTimedOut(int timeoutMinutes) {
        if (lastActivityTime == null) return false;
        return lastActivityTime.plusMinutes(timeoutMinutes).isBefore(LocalDateTime.now());
    }

    /**
     * Clôture la session et nettoie les secrets en mémoire.
     */
    public void clear() {
        this.currentUser = null;
        this.derivedKey = null;
        this.loginTime = null;
        this.lastActivityTime = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null && derivedKey != null;
    }

    public boolean isAdmin() {
        return isLoggedIn() && currentUser.getRole() == Role.ADMIN;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public SecretKey getDerivedKey() {
        return derivedKey;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public LocalDateTime getLastActivityTime() {
        return lastActivityTime;
    }
}

