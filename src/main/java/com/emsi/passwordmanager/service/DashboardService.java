package com.emsi.passwordmanager.service;

import com.emsi.passwordmanager.model.Credential;
import com.emsi.passwordmanager.repository.CredentialRepository;
import javax.crypto.SecretKey;
import java.util.*;

/**
 * Service pour le tableau de bord de sécurité et statistiques (F12).
 * Calcule les métriques clés : nombre d'entrées, mots de passe faibles, doublons, expirés, répartition par catégorie.
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class DashboardService {

    public static class DashboardStats {
        private final long totalEntries;
        private final long weakCount;
        private final long duplicateCount;
        private final long expiredCount;
        private final Map<String, Long> categoryDistribution;

        public DashboardStats(long totalEntries, long weakCount, long duplicateCount, long expiredCount, Map<String, Long> categoryDistribution) {
            this.totalEntries = totalEntries;
            this.weakCount = weakCount;
            this.duplicateCount = duplicateCount;
            this.expiredCount = expiredCount;
            this.categoryDistribution = categoryDistribution;
        }

        public long getTotalEntries() {
            return totalEntries;
        }

        public long getWeakCount() {
            return weakCount;
        }

        public long getDuplicateCount() {
            return duplicateCount;
        }

        public long getExpiredCount() {
            return expiredCount;
        }

        public Map<String, Long> getCategoryDistribution() {
            return categoryDistribution;
        }

        public double getSecurityHealthScore() {
            if (totalEntries == 0) return 100.0;
            double penalties = (weakCount * 30.0) + (duplicateCount * 40.0) + (expiredCount * 20.0);
            double score = 100.0 - (penalties / totalEntries);
            return Math.max(0.0, Math.min(100.0, Math.round(score * 10.0) / 10.0));
        }
    }

    private final CredentialRepository credentialRepository;
    private final CryptoService cryptoService;
    private final PasswordStrengthService strengthService;

    public DashboardService() {
        this.credentialRepository = new CredentialRepository();
        this.cryptoService = new CryptoService();
        this.strengthService = new PasswordStrengthService();
    }

    public DashboardService(CredentialRepository credentialRepository, CryptoService cryptoService, PasswordStrengthService strengthService) {
        this.credentialRepository = credentialRepository;
        this.cryptoService = cryptoService;
        this.strengthService = strengthService;
    }

    /**
     * Calcule l'ensemble des statistiques de sécurité du coffre pour l'utilisateur connecté.
     */
    public DashboardStats computeStats(Long userId) {
        SecretKey key = UserSession.getInstance().getDerivedKey();
        List<Credential> credentials = credentialRepository.findByUserId(userId);

        long totalEntries = credentials.size();
        long weakCount = 0;
        long expiredCount = 0;

        Map<String, Integer> passwordOccurrences = new HashMap<>();
        Map<String, Long> categoryDistribution = new HashMap<>();

        for (Credential cred : credentials) {
            // 1. Expiration
            if (cred.isExpired()) {
                expiredCount++;
            }

            // 2. Répartition par catégorie
            String catName = cred.getCategory() != null ? cred.getCategory().getName() : "Non classé";
            categoryDistribution.put(catName, categoryDistribution.getOrDefault(catName, 0L) + 1);

            // 3. Déchiffrement temporaire en mémoire pour l'audit de force et doublons
            if (key != null) {
                try {
                    String plain = cryptoService.decrypt(cred.getEncryptedSecret(), key);
                    PasswordStrengthService.AnalysisResult result = strengthService.analyze(plain);
                    if (result.getScore() < 50) {
                        weakCount++;
                    }
                    passwordOccurrences.put(plain, passwordOccurrences.getOrDefault(plain, 0) + 1);
                } catch (Exception ignored) {
                }
            }
        }

        // 4. Calcul des doublons
        long duplicateCount = passwordOccurrences.values().stream().filter(count -> count > 1).count();

        return new DashboardStats(totalEntries, weakCount, duplicateCount, expiredCount, categoryDistribution);
    }
}

