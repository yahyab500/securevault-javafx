package com.emsi.passwordmanager.model;

/**
 * Types d'événements enregistrés dans le journal d'audit (F7).
 * Règle d'or : Trace des opérations sans jamais enregistrer de secret.
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public enum AuditAction {
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    ACCOUNT_LOCKED,
    REGISTER_USER,
    CREATE_CREDENTIAL,
    UPDATE_CREDENTIAL,
    DELETE_CREDENTIAL,
    DECRYPT_SECRET,
    CREATE_CATEGORY,
    DELETE_CATEGORY,
    ADMIN_USER_STATUS_CHANGE,
    SYSTEM_INIT
}

