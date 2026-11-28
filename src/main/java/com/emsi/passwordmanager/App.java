package com.emsi.passwordmanager;

import com.emsi.passwordmanager.config.JpaUtil;
import com.emsi.passwordmanager.model.Role;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.repository.UserRepository;
import com.emsi.passwordmanager.service.AuthService;
import com.emsi.passwordmanager.service.CategoryService;
import com.emsi.passwordmanager.service.UserSession;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Point d'entrée principal de l'application JavaFX.
 * Initialise l'environnement de sécurité, la base de données et lance l'écran d'accueil.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.setPrimaryStage(primaryStage);

        // Initialisation des données de démonstration si premier lancement
        initializeDefaultData();

        // Affichage de l'écran de connexion (Membre 1)
        SceneManager.showLogin();
    }

    private void initializeDefaultData() {
        try {
            UserRepository userRepo = new UserRepository();
            AuthService authService = new AuthService();
            CategoryService categoryService = new CategoryService();

            // Création automatique de l'administrateur par défaut si absent
            Optional<User> adminOpt = userRepo.findByUsername("admin");
            if (adminOpt.isEmpty()) {
                User admin = authService.register("admin", "Admin@2026!", Role.ADMIN);
                categoryService.ensureDefaultCategories(admin);
            }

            // Création automatique d'un compte utilisateur de test
            Optional<User> userOpt = userRepo.findByUsername("ihssane");
            if (userOpt.isEmpty()) {
                User user = authService.register("ihssane", "Pass@2026!", Role.USER);
                categoryService.ensureDefaultCategories(user);
            }
        } catch (Exception e) {
            System.err.println("[App] Note : Initialisation automatique différée (" + e.getMessage() + ")");
        }
    }

    @Override
    public void stop() {
        UserSession.getInstance().clear();
        JpaUtil.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

