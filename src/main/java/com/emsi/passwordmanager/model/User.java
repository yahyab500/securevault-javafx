package com.emsi.passwordmanager.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité Utilisateur (F1 Inscription/Connexion, F2 Rôles, F11 Verrouillage).
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    /**
     * Hachage BCrypt du mot de passe maître pour l'authentification (F1).
     * Jamais de mot de passe en clair !
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /**
     * Sel cryptographique aléatoire unique (Base64) utilisé avec PBKDF2
     * pour dériver la clé symétrique AES de chiffrement du coffre (F3).
     */
    @Column(name = "crypto_salt", nullable = false, length = 64)
    private String cryptoSalt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts = 0;

    /**
     * Date de fin de verrouillage temporaire suite à 5 tentatives échouées (F11).
     */
    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Category> categories = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Credential> credentials = new ArrayList<>();

    public User() {
    }

    public User(String username, String passwordHash, String cryptoSalt, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.cryptoSalt = cryptoSalt;
        this.role = role != null ? role : Role.USER;
        this.active = true;
        this.failedAttempts = 0;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Vérifie si le compte est actuellement verrouillé (F11).
     */
    public boolean isAccountLocked() {
        return lockTime != null && lockTime.isAfter(LocalDateTime.now());
    }

    // --- Getters et Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getCryptoSalt() {
        return cryptoSalt;
    }

    public void setCryptoSalt(String cryptoSalt) {
        this.cryptoSalt = cryptoSalt;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public LocalDateTime getLockTime() {
        return lockTime;
    }

    public void setLockTime(LocalDateTime lockTime) {
        this.lockTime = lockTime;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }

    public List<Credential> getCredentials() {
        return credentials;
    }

    public void setCredentials(List<Credential> credentials) {
        this.credentials = credentials;
    }

    @Override
    public String toString() {
        // Règle de sécurité : Aucun mot de passe ni sel dans toString / logs
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", active=" + active +
                ", failedAttempts=" + failedAttempts +
                '}';
    }
}

