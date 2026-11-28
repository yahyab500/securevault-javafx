package com.emsi.passwordmanager.repository;

import com.emsi.passwordmanager.config.JpaUtil;
import com.emsi.passwordmanager.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion de la persistance des Utilisateurs.
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
public class UserRepository implements CrudRepository<User, Long> {

    @Override
    public User save(User user) {
        return JpaUtil.executeInTransaction(em -> {
            em.persist(user);
            return user;
        });
    }

    @Override
    public User update(User user) {
        return JpaUtil.executeInTransaction(em -> em.merge(user));
    }

    @Override
    public void deleteById(Long id) {
        JpaUtil.executeTransaction(em -> {
            User user = em.find(User.class, id);
            if (user != null) {
                em.remove(user);
            }
        });
    }

    @Override
    public Optional<User> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(User.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<User> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<User> query = em.createQuery("SELECT u FROM User u ORDER BY u.id ASC", User.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche d'un utilisateur par son nom d'utilisateur unique (F1).
     */
    public Optional<User> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)", User.class);
            query.setParameter("username", username.trim());
            query.setMaxResults(1);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    /**
     * Incrémente le compteur de tentatives échouées (F11).
     */
    public int incrementFailedAttempts(String username) {
        return JpaUtil.executeInTransaction(em -> {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)", User.class);
            query.setParameter("username", username.trim());
            try {
                User user = query.getSingleResult();
                user.setFailedAttempts(user.getFailedAttempts() + 1);
                em.merge(user);
                return user.getFailedAttempts();
            } catch (NoResultException e) {
                return 0;
            }
        });
    }

    /**
     * Réinitialise le compteur d'échecs après connexion réussie (F11).
     */
    public void resetFailedAttempts(String username) {
        JpaUtil.executeTransaction(em -> {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)", User.class);
            query.setParameter("username", username.trim());
            try {
                User user = query.getSingleResult();
                user.setFailedAttempts(0);
                user.setLockTime(null);
                em.merge(user);
            } catch (NoResultException ignored) {
            }
        });
    }

    /**
     * Verrouille temporairement le compte après 5 échecs de connexion (F11).
     */
    public void lockAccount(String username, int durationMinutes) {
        JpaUtil.executeTransaction(em -> {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)", User.class);
            query.setParameter("username", username.trim());
            try {
                User user = query.getSingleResult();
                user.setLockTime(LocalDateTime.now().plusMinutes(durationMinutes));
                em.merge(user);
            } catch (NoResultException ignored) {
            }
        });
    }

    /**
     * Déverrouille manuellement un compte (F6 Administration).
     */
    public void unlockAccount(Long userId) {
        JpaUtil.executeTransaction(em -> {
            User user = em.find(User.class, userId);
            if (user != null) {
                user.setFailedAttempts(0);
                user.setLockTime(null);
                em.merge(user);
            }
        });
    }

    /**
     * Change le statut actif/inactif d'un compte (F6 Administration).
     */
    public void setUserActiveStatus(Long userId, boolean active) {
        JpaUtil.executeTransaction(em -> {
            User user = em.find(User.class, userId);
            if (user != null) {
                user.setActive(active);
                em.merge(user);
            }
        });
    }
}

