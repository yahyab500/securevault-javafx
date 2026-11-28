package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.model.Role;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.service.AuthService;
import com.emsi.passwordmanager.service.UserSession;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * Contrôleur du conteneur principal et navigation (SceneManager / Sidebar).
 * Gère l'affichage dynamique et le contrôle d'accès selon le rôle (F2).
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class MainController {

    @FXML
    private Label usernameLabel;

    @FXML
    private Label roleBadge;

    @FXML
    private Button navVaultButton;

    @FXML
    private Button navGeneratorButton;

    @FXML
    private Button navDashboardButton;

    @FXML
    private Button navAdminButton;

    @FXML
    private StackPane contentArea;

    private final AuthService authService;

    public MainController() {
        this.authService = new AuthService();
    }

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            roleBadge.setText(currentUser.getRole().name());

            if (currentUser.getRole() == Role.ADMIN) {
                roleBadge.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 12px; -fx-padding: 2px 8px; -fx-font-weight: bold;");
                navAdminButton.setVisible(true);
                navAdminButton.setManaged(true);
            } else {
                roleBadge.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 12px; -fx-padding: 2px 8px; -fx-font-weight: bold;");
                navAdminButton.setVisible(false);
                navAdminButton.setManaged(false);
            }
        }

        // Vue par défaut : Le Coffre
        showVault();
    }

    @FXML
    public void showVault() {
        setActiveNav(navVaultButton);
        loadContent("/com/emsi/passwordmanager/ui/view/vault-view.fxml");
    }

    @FXML
    public void showGenerator() {
        setActiveNav(navGeneratorButton);
        loadContent("/com/emsi/passwordmanager/ui/view/generator-view.fxml");
    }

    @FXML
    public void showDashboard() {
        setActiveNav(navDashboardButton);
        loadContent("/com/emsi/passwordmanager/ui/view/dashboard-view.fxml");
    }

    @FXML
    public void showAdmin() {
        if (!UserSession.getInstance().isAdmin()) {
            SceneManager.showError("Accès refusé", "Ce module est réservé aux administrateurs (F2).");
            return;
        }
        setActiveNav(navAdminButton);
        loadContent("/com/emsi/passwordmanager/ui/view/admin-view.fxml");
    }

    @FXML
    public void handleLogout() {
        if (SceneManager.showConfirmation("Déconnexion", "Voulez-vous verrouiller votre coffre et vous déconnecter ?")) {
            authService.logout();
            SceneManager.showLogin();
        }
    }

    private void setActiveNav(Button activeButton) {
        navVaultButton.getStyleClass().remove("nav-button-active");
        navGeneratorButton.getStyleClass().remove("nav-button-active");
        navDashboardButton.getStyleClass().remove("nav-button-active");
        navAdminButton.getStyleClass().remove("nav-button-active");

        if (!activeButton.getStyleClass().contains("nav-button-active")) {
            activeButton.getStyleClass().add("nav-button-active");
        }
    }

    private void loadContent(String fxmlPath) {
        try {
            Parent view = SceneManager.loadNode(fxmlPath);
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            SceneManager.showError("Erreur", "Impossible de charger la vue : " + e.getMessage());
            e.printStackTrace();
        }
    }
}

