package com.emsi.passwordmanager.repository;

import com.emsi.passwordmanager.config.JpaUtil;
import com.emsi.passwordmanager.model.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des catégories d'identifiants (F5).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class CategoryRepository implements CrudRepository<Category, Long> {

    @Override
    public Category save(Category category) {
        return JpaUtil.executeInTransaction(em -> {
            em.persist(category);
            return category;
        });
    }

    @Override
    public Category update(Category category) {
        return JpaUtil.executeInTransaction(em -> em.merge(category));
    }

    @Override
    public void deleteById(Long id) {
        JpaUtil.executeTransaction(em -> {
            Category category = em.find(Category.class, id);
            if (category != null) {
                em.remove(category);
            }
        });
    }

    @Override
    public Optional<Category> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Category.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<Category> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Category> query = em.createQuery("SELECT c FROM Category c ORDER BY c.name ASC", Category.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Récupère toutes les catégories propres à un utilisateur donné.
     */
    public List<Category> findByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Category> query = em.createQuery(
                    "SELECT c FROM Category c WHERE c.user.id = :userId ORDER BY c.name ASC", Category.class);
            query.setParameter("userId", userId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche une catégorie par son nom pour un utilisateur.
     */
    public Optional<Category> findByNameAndUserId(String name, Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Category> query = em.createQuery(
                    "SELECT c FROM Category c WHERE LOWER(c.name) = LOWER(:name) AND c.user.id = :userId", Category.class);
            query.setParameter("name", name.trim());
            query.setParameter("userId", userId);
            query.setMaxResults(1);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }
}

