package com.emsi.passwordmanager.repository;

import java.util.List;
import java.util.Optional;

/**
 * Interface générique de base pour les opérations CRUD.
 * Responsable : Yahya Boujabit (Membre 2) & Ihssane Fouah (Membre 1)
 */
public interface CrudRepository<T, ID> {
    T save(T entity);
    T update(T entity);
    void deleteById(ID id);
    Optional<T> findById(ID id);
    List<T> findAll();
}

