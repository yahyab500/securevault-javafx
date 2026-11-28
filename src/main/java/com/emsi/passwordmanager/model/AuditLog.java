package com.emsi.passwordmanager.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité Journal d'Audit (F7).
 * Consigne toutes les actions de sécurité et d'accès.
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AuditAction action;

    @Column(nullable = false, length = 255)
    private String details;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(name = "ip_address", nullable = false, length = 50)
    private String ipAddress = "127.0.0.1";

    public AuditLog() {
    }

    public AuditLog(User user, AuditAction action, String details) {
        this.user = user;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
        this.ipAddress = "127.0.0.1";
    }

    public AuditLog(User user, AuditAction action, String details, String ipAddress) {
        this.user = user;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
        this.ipAddress = (ipAddress != null && !ipAddress.isBlank()) ? ipAddress : "127.0.0.1";
    }

    // --- Getters et Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AuditAction getAction() {
        return action;
    }

    public void setAction(AuditAction action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + id +
                ", action=" + action +
                ", details='" + details + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}

