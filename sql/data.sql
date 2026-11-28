-- =====================================================================
-- Projet Java Avancé EMSI - Sujet 25 : Gestionnaire de Mots de Passe
-- Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
-- Données initiales et de démonstration
-- =====================================================================

USE password_manager_db;

-- Mot de passe maître de l'admin : Admin@2026!
-- Hash BCrypt ($2a$12$...) généré par CryptoService
INSERT INTO users (id, username, password_hash, crypto_salt, role, failed_attempts, lock_time, is_active, created_at)
VALUES 
(1, 'admin', '$2a$12$FHn/GFwHG9dpCU/noK3H5O4aW.o43Zc1.bQ9nWGPte.NOHYGCveAe', 'mK9b+L1qPv5wEr6tY7u8I9o0P1a2S3d4', 'ADMIN', 0, NULL, TRUE, NOW()),
(2, 'ihssane', '$2a$12$SbOCM3tKciTevlGZlCENLu.y02/IOZEFPx2PSSVyZ2g/vtMS3kxJe', 'xR4t+W9qPv1mEr2tY3u4I5o6P7a8S9d0', 'USER', 0, NULL, TRUE, NOW())
ON DUPLICATE KEY UPDATE password_hash=VALUES(password_hash), crypto_salt=VALUES(crypto_salt);

-- Catégories par défaut pour l'utilisateur ihssane (id=2)
INSERT INTO categories (id, name, color, user_id)
VALUES
(1, 'Banque & Finances', '#e74c3c', 2),
(2, 'Réseaux Sociaux', '#3498db', 2),
(3, 'Travail & EMSI', '#2ecc71', 2),
(4, 'Messagerie & Cloud', '#f39c12', 2)
ON DUPLICATE KEY UPDATE name=name;

-- Log initial de démarrage
INSERT INTO audit_logs (user_id, action, details, timestamp, ip_address)
VALUES
(1, 'SYSTEM_INIT', 'Initialisation de la base de données avec comptes de démo', NOW(), '127.0.0.1');

