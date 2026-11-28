package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.service.AuthService;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Contrôleur de l'écran de connexion (F1, F2, F11).
 * Responsable : Ihssane Fouah (Membre 1 - Lead Sécurité & Noyau)
 */
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final AuthService authService;

    public LoginController() {
        this.authService = new AuthService();
    }

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        try {
            // Authentification et dérivation de clé de coffre
            authService.login(username, password);

            // Redirection vers l'application principale
            SceneManager.showMainApp();
        } catch (SecurityException | IllegalArgumentException e) {
            showError(e.getMessage());
            passwordField.clear();
        } catch (Exception e) {
            showError("Erreur système : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleGoToRegister() {
        SceneManager.showRegister();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}

