package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.model.Role;
import com.emsi.passwordmanager.service.AuthService;
import com.emsi.passwordmanager.service.CategoryService;
import com.emsi.passwordmanager.service.PasswordPolicyService;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Contrôleur de l'écran d'inscription (F1, F2).
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private ComboBox<Role> roleComboBox;

    @FXML
    private Label errorLabel;

    private final AuthService authService;
    private final CategoryService categoryService;
    private final PasswordPolicyService policyService;

    public RegisterController() {
        this.authService = new AuthService();
        this.categoryService = new CategoryService();
        this.policyService = new PasswordPolicyService();
    }

    @FXML
    public void initialize() {
        roleComboBox.getItems().setAll(Role.USER, Role.ADMIN);
        roleComboBox.setValue(Role.USER);
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();
        Role role = roleComboBox.getValue();

        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            showError("Veuillez renseigner tous les champs obligatoires.");
            return;
        }

        if (!password.equals(confirm)) {
            showError("Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            // Validation politique de sécurité sur le mot de passe maître
            policyService.validatePasswordPolicy(password);

            // Inscription sécurisée (hash BCrypt + sel cryptographique unique)
            var newUser = authService.register(username, password, role);

            // Initialisation des catégories par défaut
            categoryService.ensureDefaultCategories(newUser);

            SceneManager.showInfo("Succès", "Votre coffre-fort a été créé avec succès ! Connectez-vous maintenant.");
            SceneManager.showLogin();
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleGoToLogin() {
        SceneManager.showLogin();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}

