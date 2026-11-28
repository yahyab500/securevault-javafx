package com.emsi.passwordmanager.repository;

import com.emsi.passwordmanager.config.JpaUtil;
import com.emsi.passwordmanager.model.Credential;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour les identifiants chiffrés du coffre (F4).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class CredentialRepository implements CrudRepository<Credential, Long> {

    @Override
    public Credential save(Credential credential) {
        return JpaUtil.executeInTransaction(em -> {
            credential.setLastModified(LocalDateTime.now());
            em.persist(credential);
            return credential;
        });
    }

    @Override
    public Credential update(Credential credential) {
        return JpaUtil.executeInTransaction(em -> {
            credential.setLastModified(LocalDateTime.now());
            return em.merge(credential);
        });
    }

    @Override
    public void deleteById(Long id) {
        JpaUtil.executeTransaction(em -> {
            Credential credential = em.find(Credential.class, id);
            if (credential != null) {
                em.remove(credential);
            }
        });
    }

    @Override
    public Optional<Credential> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Credential.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<Credential> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Credential> query = em.createQuery("SELECT c FROM Credential c ORDER BY c.title ASC", Credential.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Récupère tous les identifiants appartenant à un utilisateur spécifique.
     */
    public List<Credential> findByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Credential> query = em.createQuery(
                    "SELECT c FROM Credential c LEFT JOIN FETCH c.category WHERE c.user.id = :userId ORDER BY c.title ASC", Credential.class);
            query.setParameter("userId", userId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Filtre les identifiants par utilisateur et catégorie.
     */
    public List<Credential> findByUserIdAndCategoryId(Long userId, Long categoryId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Credential> query = em.createQuery(
                    "SELECT c FROM Credential c LEFT JOIN FETCH c.category WHERE c.user.id = :userId AND c.category.id = :categoryId ORDER BY c.title ASC", Credential.class);
            query.setParameter("userId", userId);
            query.setParameter("categoryId", categoryId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche textuelle dans le titre, le login ou l'URL (Version 2).
     */
    public List<Credential> searchByKeyword(Long userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findByUserId(userId);
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Credential> query = em.createQuery(
                    "SELECT c FROM Credential c LEFT JOIN FETCH c.category " +
                    "WHERE c.user.id = :userId AND (" +
                    "LOWER(c.title) LIKE LOWER(:kw) OR " +
                    "LOWER(c.login) LIKE LOWER(:kw) OR " +
                    "LOWER(c.url) LIKE LOWER(:kw)) ORDER BY c.title ASC", Credential.class);
            query.setParameter("userId", userId);
            query.setParameter("kw", "%" + keyword.trim() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Récupère les identifiants expirés pour un utilisateur (F10 / F12).
     */
    public List<Credential> findExpiredByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Credential> query = em.createQuery(
                    "SELECT c FROM Credential c WHERE c.user.id = :userId AND c.expiresAt IS NOT NULL AND c.expiresAt < :now", Credential.class);
            query.setParameter("userId", userId);
            query.setParameter("now", LocalDateTime.now());
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Nombre total d'identifiants d'un utilisateur.
     */
    public long countByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(c) FROM Credential c WHERE c.user.id = :userId", Long.class);
            query.setParameter("userId", userId);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}

