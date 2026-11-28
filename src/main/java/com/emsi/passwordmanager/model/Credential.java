package com.emsi.passwordmanager.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité Identifiant Chiffré du Coffre (F3 Chiffrement, F4 CRUD, F10 Expiration).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
@Entity
@Table(name = "credentials")
public class Credential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 150)
    private String login;

    /**
     * Secret chiffré en AES-256-GCM.
     * Format : Base64(IV [12 octets] + CipherText + Tag d'authentification [16 octets]).
     * Règle de sécurité stricte : Aucun mot de passe en clair en base !
     */
    @Column(name = "encrypted_secret", nullable = false, columnDefinition = "TEXT")
    private String encryptedSecret;

    @Column(length = 255)
    private String url;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "last_modified", nullable = false)
    private LocalDateTime lastModified = LocalDateTime.now();

    /**
     * Date d'expiration selon la politique de mots de passe (F10).
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Credential() {
    }

    public Credential(String title, String login, String encryptedSecret, String url, String notes, Category category, User user) {
        this.title = title;
        this.login = login;
        this.encryptedSecret = encryptedSecret;
        this.url = url;
        this.notes = notes;
        this.category = category;
        this.user = user;
        this.lastModified = LocalDateTime.now();
    }

    /**
     * Vérifie si le mot de passe est expiré par rapport à la politique (F10).
     */
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    // --- Getters et Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getEncryptedSecret() {
        return encryptedSecret;
    }

    public void setEncryptedSecret(String encryptedSecret) {
        this.encryptedSecret = encryptedSecret;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public String toString() {
        // Règle de sécurité : JAMAIS de secret chiffré dans toString / logs
        return "Credential{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", login='" + login + '\'' +
                ", url='" + url + '\'' +
                ", category=" + (category != null ? category.getName() : "Aucune") +
                ", lastModified=" + lastModified +
                ", expired=" + isExpired() +
                '}';
    }
}

