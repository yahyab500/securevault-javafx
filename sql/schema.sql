-- =====================================================================
-- Projet Java Avancé EMSI - Sujet 25 : Gestionnaire de Mots de Passe
-- Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
-- Script de création de la base de données relationnelle MySQL
-- =====================================================================

CREATE DATABASE IF NOT EXISTS password_manager_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE password_manager_db;

-- 1. Table des utilisateurs (F1, F2, F11)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL, -- Hachage BCrypt du mot de passe maître
    crypto_salt VARCHAR(64) NOT NULL,    -- Sel cryptographique unique pour dérivation PBKDF2/AES-GCM
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    failed_attempts INT NOT NULL DEFAULT 0,
    lock_time DATETIME NULL,             -- Date de déblocage si le compte a été verrouillé
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Table des catégories (F5)
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(10) NOT NULL DEFAULT '#3498db',
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_category_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Table des identifiants chiffrés du coffre (F3, F4, F10)
CREATE TABLE IF NOT EXISTS credentials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    login VARCHAR(150) NOT NULL,
    encrypted_secret TEXT NOT NULL,      -- Secret chiffré en AES-256-GCM (Base64 contenant IV + ciphertext + tag)
    url VARCHAR(255) NULL,
    notes TEXT NULL,
    last_modified DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at DATETIME NULL,            -- Date d'expiration selon politique (F10)
    category_id BIGINT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_credential_category FOREIGN KEY (category_id) 
        REFERENCES categories(id) ON DELETE SET NULL,
    CONSTRAINT fk_credential_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Table du journal d'audit (F7 - Sans aucun secret)
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    action VARCHAR(50) NOT NULL,        -- LOGIN_SUCCESS, LOGIN_FAILED, ACCOUNT_LOCKED, CREATE_CREDENTIAL, etc.
    details VARCHAR(255) NOT NULL,      -- Détails de l'opération
    timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(50) NOT NULL DEFAULT '127.0.0.1',
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

