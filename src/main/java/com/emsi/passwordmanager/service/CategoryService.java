package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.AuditAction;
import com.emsi.passwordmanager.model.AuditLog;
import com.emsi.passwordmanager.model.Category;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.repository.AuditLogRepository;
import com.emsi.passwordmanager.repository.CategoryRepository;

import java.util.List;

/**
 * Service de gestion des catégories d'identifiants (F5).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final AuditLogRepository auditLogRepository;

    public CategoryService() {
        this.categoryRepository = new CategoryRepository();
        this.auditLogRepository = new AuditLogRepository();
    }

    public CategoryService(CategoryRepository categoryRepository, AuditLogRepository auditLogRepository) {
        this.categoryRepository = categoryRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public Category createCategory(String name, String color) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("Aucune session active.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie ne peut pas être vide.");
        }

        if (categoryRepository.findByNameAndUserId(name, currentUser.getId()).isPresent()) {
            throw new IllegalArgumentException("Une catégorie avec ce nom existe déjà.");
        }

        Category cat = new Category(name.trim(), color, currentUser);
        Category saved = categoryRepository.save(cat);

        auditLogRepository.save(new AuditLog(currentUser, AuditAction.CREATE_CATEGORY, "Création catégorie : " + saved.getName()));
        return saved;
    }

    public List<Category> getUserCategories(Long userId) {
        return categoryRepository.findByUserId(userId);
    }

    public void deleteCategory(Long categoryId) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("Session requise.");
        }

        categoryRepository.findById(categoryId).ifPresent(c -> {
            if (c.getUser().getId().equals(currentUser.getId())) {
                categoryRepository.deleteById(categoryId);
                auditLogRepository.save(new AuditLog(currentUser, AuditAction.DELETE_CATEGORY, "Suppression catégorie : " + c.getName()));
            }
        });
    }

    public void ensureDefaultCategories(User user) {
        if (user == null) return;
        List<Category> existing = categoryRepository.findByUserId(user.getId());
        if (existing.isEmpty()) {
            categoryRepository.save(new Category("Banque & Finances", "#e74c3c", user));
            categoryRepository.save(new Category("Réseaux Sociaux", "#3498db", user));
            categoryRepository.save(new Category("Travail & EMSI", "#2ecc71", user));
            categoryRepository.save(new Category("Messagerie & Cloud", "#f39c12", user));
        }
    }
}

