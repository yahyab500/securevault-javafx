package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.AuditAction;
import com.emsi.passwordmanager.model.AuditLog;
import com.emsi.passwordmanager.model.Role;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.repository.AuditLogRepository;
import com.emsi.passwordmanager.repository.UserRepository;

import javax.crypto.SecretKey;
import java.util.Optional;

/**
 * Service d'authentification et de gestion des comptes (F1, F2, F11).
 * Gère les vérifications de mot de passe maître, dérive la clé AES et gère le verrouillage.
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final CryptoService cryptoService;

    public AuthService() {
        this.userRepository = new UserRepository();
        this.auditLogRepository = new AuditLogRepository();
        this.cryptoService = new CryptoService();
    }

    public AuthService(UserRepository userRepository, AuditLogRepository auditLogRepository, CryptoService cryptoService) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.cryptoService = cryptoService;
    }

    /**
     * Authentifie un utilisateur (F1), applique les verrouillages (F11) et dérive la clé de session (F3).
     */
    public User login(String username, String masterPassword) {
        if (username == null || username.isBlank() || masterPassword == null || masterPassword.isEmpty()) {
            throw new IllegalArgumentException("Le nom d'utilisateur et le mot de passe sont obligatoires.");
        }

        Optional<User> optionalUser = userRepository.findByUsername(username.trim());
        if (optionalUser.isEmpty()) {
            auditLogRepository.save(new AuditLog(null, AuditAction.LOGIN_FAILED, "Identifiant inexistant : " + username.trim()));
            throw new SecurityException("Identifiants incorrects.");
        }

        User user = optionalUser.get();

        // 1. Vérification si le compte est désactivé par un admin (F6)
        if (!user.isActive()) {
            throw new SecurityException("Votre compte a été désactivé par un administrateur.");
        }

        // 2. Vérification du verrouillage temporaire (F11)
        if (user.isAccountLocked()) {
            auditLogRepository.save(new AuditLog(user, AuditAction.LOGIN_FAILED, "Tentative sur un compte temporairement verrouillé"));
            throw new SecurityException("Compte verrouillé suite à 5 tentatives infructueuses. Veuillez réessayer plus tard.");
        }

        // 3. Vérification du mot de passe maître via BCrypt (F1)
        boolean passwordMatches = cryptoService.checkPassword(masterPassword, user.getPasswordHash());
        if (!passwordMatches) {
            int attempts = userRepository.incrementFailedAttempts(user.getUsername());
            auditLogRepository.save(new AuditLog(user, AuditAction.LOGIN_FAILED, "Échec n°" + attempts));

            if (attempts >= MAX_FAILED_ATTEMPTS) {
                userRepository.lockAccount(user.getUsername(), LOCKOUT_DURATION_MINUTES);
                auditLogRepository.save(new AuditLog(user, AuditAction.ACCOUNT_LOCKED, "Verrouillage 15min après 5 échecs"));
                throw new SecurityException("Compte verrouillé pour " + LOCKOUT_DURATION_MINUTES + " minutes suite à " + MAX_FAILED_ATTEMPTS + " échecs consécutifs.");
            }

            int remaining = MAX_FAILED_ATTEMPTS - attempts;
            throw new SecurityException("Mot de passe incorrect. Tentatives restantes : " + remaining);
        }

        // 4. Succès : Réinitialisation du compteur d'échecs
        userRepository.resetFailedAttempts(user.getUsername());

        // 5. Dérivation de la clé symétrique AES-256 à partir du mot de passe maître (F3)
        SecretKey derivedKey = cryptoService.deriveKey(masterPassword.toCharArray(), user.getCryptoSalt());

        // 6. Démarrage de la session en mémoire
        UserSession.getInstance().startSession(user, derivedKey);

        // 7. Audit log (sans jamais inscrire de mot de passe dans le journal !)
        auditLogRepository.save(new AuditLog(user, AuditAction.LOGIN_SUCCESS, "Connexion réussie avec rôle " + user.getRole()));

        return user;
    }

    /**
     * Inscription d'un nouvel utilisateur (F1).
     */
    public User register(String username, String masterPassword, Role role) {
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Le nom d'utilisateur doit contenir au moins 3 caractères.");
        }
        if (masterPassword == null || masterPassword.length() < 8) {
            throw new IllegalArgumentException("Le mot de passe maître doit comporter au moins 8 caractères.");
        }

        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris.");
        }

        // 1. Hachage du mot de passe maître avec BCrypt
        String passwordHash = cryptoService.hashPassword(masterPassword);

        // 2. Génération d'un sel cryptographique dédié pour AES-GCM
        String cryptoSalt = cryptoService.generateCryptoSalt();

        User newUser = new User(username.trim(), passwordHash, cryptoSalt, role != null ? role : Role.USER);
        User savedUser = userRepository.save(newUser);

        // 3. Journalisation de l'inscription
        auditLogRepository.save(new AuditLog(savedUser, AuditAction.REGISTER_USER, "Création du compte utilisateur"));

        return savedUser;
    }

    /**
     * Déconnexion sécurisée (F1 / F2).
     */
    public void logout() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user != null) {
            auditLogRepository.save(new AuditLog(user, AuditAction.LOGIN_SUCCESS, "Déconnexion de l'utilisateur"));
        }
        UserSession.getInstance().clear();
    }
}

