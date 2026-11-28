package com.emsi.passwordmanager.ui;

import com.emsi.passwordmanager.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Gestionnaire centralisé de navigation et de basculement des écrans (SceneManager).
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class SceneManager {

    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("🛡️ Gestionnaire de Mots de Passe - Sécurisé AES-256");
        primaryStage.setResizable(true);
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Affiche l'écran de connexion (LoginView - Membre 1).
     */
    public static void showLogin() {
        switchScene("/com/emsi/passwordmanager/ui/view/login-view.fxml", 520, 620, 480, 560);
    }

    /**
     * Affiche l'écran d'inscription (RegisterView - Membre 1).
     */
    public static void showRegister() {
        switchScene("/com/emsi/passwordmanager/ui/view/register-view.fxml", 520, 660, 480, 580);
    }

    /**
     * Affiche la vue principale après authentification réussie.
     */
    public static void showMainApp() {
        switchScene("/com/emsi/passwordmanager/ui/view/main-view.fxml", 1120, 740, 960, 640);
    }

    public static Parent loadNode(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlPath));
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Erreur de chargement du composant FXML : " + fxmlPath, e);
        }
    }

    private static void switchScene(String fxmlPath, double width, double height, double minWidth, double minHeight) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);

            // Injection du CSS global
            scene.getStylesheets().add(
                    Objects.requireNonNull(App.class.getResource("/com/emsi/passwordmanager/ui/css/style.css")).toExternalForm()
            );

            primaryStage.setMinWidth(minWidth);
            primaryStage.setMinHeight(minHeight);
            primaryStage.setScene(scene);
            primaryStage.setWidth(width);
            primaryStage.setHeight(height);
            primaryStage.setResizable(true); // Autorise l'agrandissement et le bouton Maximiser
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur d'affichage", "Impossible de charger l'écran : " + e.getMessage());
        }
    }

    // --- Helpers d'Alertes et Dialogues (F13 Gestion des erreurs) ---

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Avertissement");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(title);
        alert.setContentText(message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}

