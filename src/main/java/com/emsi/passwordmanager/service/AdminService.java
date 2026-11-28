package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.AuditAction;
import com.emsi.passwordmanager.model.AuditLog;
import com.emsi.passwordmanager.model.Role;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.repository.AuditLogRepository;
import com.emsi.passwordmanager.repository.UserRepository;

import java.util.List;

/**
 * Service d'administration des utilisateurs (F6).
 * Permet à un administrateur de lister les comptes, activer/désactiver, ou déverrouiller un compte bloqué.
 * Responsable : Rayan Sdaq (Membre 3) & Ihssane Fouah (Membre 1)
 */
public class AdminService {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminService() {
        this.userRepository = new UserRepository();
        this.auditLogRepository = new AuditLogRepository();
    }

    public AdminService(UserRepository userRepository, AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
    }

    private void checkAdminAccess() {
        if (!UserSession.getInstance().isAdmin()) {
            throw new SecurityException("Accès refusé : Seul un administrateur peut effectuer cette action.");
        }
    }

    public List<User> getAllUsers() {
        checkAdminAccess();
        return userRepository.findAll();
    }

    public void toggleUserActive(Long targetUserId) {
        checkAdminAccess();
        User admin = UserSession.getInstance().getCurrentUser();
        if (admin.getId().equals(targetUserId)) {
            throw new IllegalArgumentException("Un administrateur ne peut pas désactiver son propre compte.");
        }

        userRepository.findById(targetUserId).ifPresent(user -> {
            boolean newStatus = !user.isActive();
            userRepository.setUserActiveStatus(targetUserId, newStatus);
            auditLogRepository.save(new AuditLog(admin, AuditAction.ADMIN_USER_STATUS_CHANGE, 
                    "Changement de statut pour " + user.getUsername() + " -> " + (newStatus ? "ACTIF" : "INACTIF")));
        });
    }

    public void unlockUser(Long targetUserId) {
        checkAdminAccess();
        User admin = UserSession.getInstance().getCurrentUser();
        userRepository.findById(targetUserId).ifPresent(user -> {
            userRepository.unlockAccount(targetUserId);
            auditLogRepository.save(new AuditLog(admin, AuditAction.ADMIN_USER_STATUS_CHANGE, 
                    "Déverrouillage manuel du compte : " + user.getUsername()));
        });
    }

    public List<AuditLog> getRecentAuditLogs(int limit) {
        checkAdminAccess();
        return auditLogRepository.findRecent(limit);
    }
}

