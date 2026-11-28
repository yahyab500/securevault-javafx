package com.emsi.passwordmanager.repository;

import com.emsi.passwordmanager.config.JpaUtil;
import com.emsi.passwordmanager.model.AuditAction;
import com.emsi.passwordmanager.model.AuditLog;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour le journal d'audit (F7).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class AuditLogRepository implements CrudRepository<AuditLog, Long> {

    @Override
    public AuditLog save(AuditLog log) {
        return JpaUtil.executeInTransaction(em -> {
            em.persist(log);
            return log;
        });
    }

    @Override
    public AuditLog update(AuditLog log) {
        return JpaUtil.executeInTransaction(em -> em.merge(log));
    }

    @Override
    public void deleteById(Long id) {
        JpaUtil.executeTransaction(em -> {
            AuditLog log = em.find(AuditLog.class, id);
            if (log != null) {
                em.remove(log);
            }
        });
    }

    @Override
    public Optional<AuditLog> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(AuditLog.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<AuditLog> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<AuditLog> query = em.createQuery(
                    "SELECT a FROM AuditLog a ORDER BY a.timestamp DESC", AuditLog.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Récupère l'historique d'audit pour un utilisateur spécifique.
     */
    public List<AuditLog> findByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<AuditLog> query = em.createQuery(
                    "SELECT a FROM AuditLog a WHERE a.user.id = :userId ORDER BY a.timestamp DESC", AuditLog.class);
            query.setParameter("userId", userId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Récupère les N derniers événements du journal (pour l'administration ou dashboard).
     */
    public List<AuditLog> findRecent(int limit) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<AuditLog> query = em.createQuery(
                    "SELECT a FROM AuditLog a ORDER BY a.timestamp DESC", AuditLog.class);
            query.setMaxResults(limit);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Filtre les logs par type d'action.
     */
    public List<AuditLog> findByAction(AuditAction action) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<AuditLog> query = em.createQuery(
                    "SELECT a FROM AuditLog a WHERE a.action = :action ORDER BY a.timestamp DESC", AuditLog.class);
            query.setParameter("action", action);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}

