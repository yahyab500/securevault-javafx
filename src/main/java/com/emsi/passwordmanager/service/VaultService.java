package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.*;
import com.emsi.passwordmanager.repository.AuditLogRepository;
import com.emsi.passwordmanager.repository.CategoryRepository;
import com.emsi.passwordmanager.repository.CredentialRepository;
import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service de gestion du coffre-fort numérique (F4 CRUD Identifiants, F7 Audit).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class VaultService {

    private final CredentialRepository credentialRepository;
    private final CategoryRepository categoryRepository;
    private final AuditLogRepository auditLogRepository;
    private final CryptoService cryptoService;
    private final PasswordPolicyService policyService;

    public VaultService() {
        this.credentialRepository = new CredentialRepository();
        this.categoryRepository = new CategoryRepository();
        this.auditLogRepository = new AuditLogRepository();
        this.cryptoService = new CryptoService();
        this.policyService = new PasswordPolicyService(credentialRepository, cryptoService);
    }

    public VaultService(CredentialRepository credentialRepository, CategoryRepository categoryRepository,
                        AuditLogRepository auditLogRepository, CryptoService cryptoService, PasswordPolicyService policyService) {
        this.credentialRepository = credentialRepository;
        this.categoryRepository = categoryRepository;
        this.auditLogRepository = auditLogRepository;
        this.cryptoService = cryptoService;
        this.policyService = policyService;
    }

    /**
     * Crée et enregistre un nouvel identifiant chiffré dans le coffre (F4).
     */
    public Credential createCredential(String title, String login, String plainPassword, 
                                       String url, String notes, Long categoryId, int expirationDays) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        SecretKey key = UserSession.getInstance().getDerivedKey();

        if (currentUser == null || key == null) {
            throw new IllegalStateException("Aucun utilisateur connecté pour créer un identifiant.");
        }
        if (title == null || title.isBlank() || login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le titre et l'identifiant (login) sont obligatoires.");
        }

        // 1. Validation de la politique de sécurité (F10)
        policyService.validatePasswordPolicy(plainPassword);

        // 2. Interdiction des doublons (F10)
        policyService.ensureNoDuplicatePassword(plainPassword, currentUser.getId(), null);

        // 3. Chiffrement AES-256-GCM (F3)
        String encryptedSecret = cryptoService.encrypt(plainPassword, key);

        // 4. Catégorie optionnelle (F5)
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId).orElse(null);
        }

        Credential credential = new Credential(title.trim(), login.trim(), encryptedSecret, url, notes, category, currentUser);
        credential.setExpiresAt(policyService.calculateExpirationDate(expirationDays));

        Credential saved = credentialRepository.save(credential);

        // 5. Audit (F7 - Sans secret dans le log !)
        auditLogRepository.save(new AuditLog(currentUser, AuditAction.CREATE_CREDENTIAL, "Création de l'entrée : " + saved.getTitle()));

        return saved;
    }

    /**
     * Met à jour une entrée existante du coffre (F4).
     */
    public Credential updateCredential(Long credentialId, String title, String login, String newPlainPassword, 
                                       String url, String notes, Long categoryId, int expirationDays) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        SecretKey key = UserSession.getInstance().getDerivedKey();

        if (currentUser == null || key == null) {
            throw new IllegalStateException("Session invalide.");
        }

        Credential credential = credentialRepository.findById(credentialId)
                .orElseThrow(() -> new IllegalArgumentException("Identifiant introuvable."));

        if (!credential.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Accès refusé à cette entrée du coffre.");
        }

        credential.setTitle(title.trim());
        credential.setLogin(login.trim());
        credential.setUrl(url);
        credential.setNotes(notes);

        // Si le mot de passe a été modifié
        if (newPlainPassword != null && !newPlainPassword.isBlank()) {
            policyService.validatePasswordPolicy(newPlainPassword);
            policyService.ensureNoDuplicatePassword(newPlainPassword, currentUser.getId(), credentialId);
            credential.setEncryptedSecret(cryptoService.encrypt(newPlainPassword, key));
            credential.setExpiresAt(policyService.calculateExpirationDate(expirationDays));
        }

        if (categoryId != null) {
            credential.setCategory(categoryRepository.findById(categoryId).orElse(null));
        } else {
            credential.setCategory(null);
        }

        credential.setLastModified(LocalDateTime.now());
        Credential updated = credentialRepository.update(credential);

        auditLogRepository.save(new AuditLog(currentUser, AuditAction.UPDATE_CREDENTIAL, "Mise à jour de l'entrée : " + updated.getTitle()));

        return updated;
    }

    /**
     * Supprime une entrée du coffre (F4).
     */
    public void deleteCredential(Long credentialId) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("Session requise.");
        }

        Optional<Credential> optional = credentialRepository.findById(credentialId);
        if (optional.isPresent()) {
            Credential cred = optional.get();
            if (!cred.getUser().getId().equals(currentUser.getId())) {
                throw new SecurityException("Vous n'êtes pas autorisé à supprimer cette entrée.");
            }
            credentialRepository.deleteById(credentialId);
            auditLogRepository.save(new AuditLog(currentUser, AuditAction.DELETE_CREDENTIAL, "Suppression de l'entrée : " + cred.getTitle()));
        }
    }

    /**
     * Déchiffre en mémoire le mot de passe d'une entrée (F3 / F4).
     */
    public String decryptCredentialPassword(Credential credential) {
        SecretKey key = UserSession.getInstance().getDerivedKey();
        User currentUser = UserSession.getInstance().getCurrentUser();

        if (key == null || currentUser == null) {
            throw new IllegalStateException("Session verrouillée ou expirée.");
        }

        if (!credential.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Accès non autorisé à cet identifiant.");
        }

        String plain = cryptoService.decrypt(credential.getEncryptedSecret(), key);
        auditLogRepository.save(new AuditLog(currentUser, AuditAction.DECRYPT_SECRET, "Accès au secret de : " + credential.getTitle()));
        return plain;
    }

    public List<Credential> getUserCredentials(Long userId) {
        return credentialRepository.findByUserId(userId);
    }

    public List<Credential> searchCredentials(Long userId, String keyword) {
        return credentialRepository.searchByKeyword(userId, keyword);
    }

    public List<Credential> getCredentialsByCategory(Long userId, Long categoryId) {
        return credentialRepository.findByUserIdAndCategoryId(userId, categoryId);
    }
}

