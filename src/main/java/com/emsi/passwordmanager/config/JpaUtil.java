package com.emsi.passwordmanager.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Gestionnaire centralisé du cycle de vie JPA et des transactions.
 * Règle de sécurité : "Un EntityManager par opération et transactions explicites".
 * Responsable : Ihssane Fouah (Membre 1) & Yahya Boujabit (Membre 2)
 */
public class JpaUtil {

    private static String persistenceUnitName = "passwordManagerPU";
    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    /**
     * Permet de basculer sur l'unité de test (H2 in-memory).
     */
    public static synchronized void setPersistenceUnitName(String puName) {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
        persistenceUnitName = puName;
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            try {
                emf = Persistence.createEntityManagerFactory(persistenceUnitName);
            } catch (Exception e) {
                // Si la connexion MySQL échoue, repli automatique vers l'unité de test en mémoire (H2)
                System.err.println("[JpaUtil] Avertissement : Impossible d'ouvrir " + persistenceUnitName + 
                                   " (" + e.getMessage() + "). Basculement sur l'unité de secours H2.");
                if (e.getCause() != null) {
                    System.err.println("[JpaUtil] Cause racine : " + e.getCause().getMessage());
                }
                persistenceUnitName = "passwordManagerTestPU";
                emf = Persistence.createEntityManagerFactory(persistenceUnitName);
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Exécute une opération avec transaction explicite sans retour de valeur.
     */
    public static void executeTransaction(Consumer<EntityManager> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            action.accept(em);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erreur lors de la transaction : " + e.getMessage(), e);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Exécute une opération avec transaction explicite et retour de valeur.
     */
    public static <T> T executeInTransaction(Function<EntityManager, T> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = action.apply(em);
            tx.commit();
            return result;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erreur lors de la transaction : " + e.getMessage(), e);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}

