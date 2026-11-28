package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.model.AuditLog;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.service.AdminService;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Contrôleur du module d'Administration et Journal d'Audit (F6, F7).
 * Réservé exclusivement au rôle ADMIN (F2).
 * Responsable : Rayan Sdaq (Membre 3) & Ihssane Fouah (Membre 1)
 */
public class AdminController {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, String> userIdColumn;

    @FXML
    private TableColumn<User, String> userUsernameColumn;

    @FXML
    private TableColumn<User, String> userRoleColumn;

    @FXML
    private TableColumn<User, String> userStatusColumn;

    @FXML
    private TableColumn<User, String> userLockColumn;

    @FXML
    private TableColumn<User, Void> userActionsColumn;

    @FXML
    private TableView<AuditLog> auditTable;

    @FXML
    private TableColumn<AuditLog, String> auditTimestampColumn;

    @FXML
    private TableColumn<AuditLog, String> auditUserColumn;

    @FXML
    private TableColumn<AuditLog, String> auditActionColumn;

    @FXML
    private TableColumn<AuditLog, String> auditDetailsColumn;

    private final AdminService adminService;
    private final ObservableList<User> userList = FXCollections.observableArrayList();
    private final ObservableList<AuditLog> auditList = FXCollections.observableArrayList();

    public AdminController() {
        this.adminService = new AdminService();
    }

    @FXML
    public void initialize() {
        setupUserTable();
        setupAuditTable();
        loadData();
    }

    private void setupUserTable() {
        userIdColumn.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        userUsernameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));
        userRoleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole().name()));
        userStatusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isActive() ? "✅ Actif" : "⛔ Inactif"));
        userLockColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().isAccountLocked() ? "🔒 Verrouillé" : "🔓 Déverrouillé (" + data.getValue().getFailedAttempts() + " échecs)"
        ));

        userActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button toggleBtn = new Button();
            private final Button unlockBtn = new Button("🔓 Débloquer");
            private final HBox pane = new HBox(6, toggleBtn, unlockBtn);

            {
                pane.setStyle("-fx-alignment: CENTER_LEFT;");
                unlockBtn.setStyle("-fx-background-color: #27ae60; -fx-padding: 4 8;");
                toggleBtn.setStyle("-fx-padding: 4 8;");

                toggleBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    adminService.toggleUserActive(u.getId());
                    loadData();
                });

                unlockBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    adminService.unlockUser(u.getId());
                    loadData();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    User u = getTableView().getItems().get(getIndex());
                    toggleBtn.setText(u.isActive() ? "⛔ Désactiver" : "✅ Activer");
                    toggleBtn.setStyle(u.isActive() ? "-fx-background-color: #e74c3c; -fx-padding: 4 8;" : "-fx-background-color: #3498db; -fx-padding: 4 8;");
                    unlockBtn.setVisible(u.isAccountLocked());
                    setGraphic(pane);
                }
            }
        });

        userTable.setItems(userList);
    }

    private void setupAuditTable() {
        auditTimestampColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getTimestamp() != null ? data.getValue().getTimestamp().toString().replace('T', ' ') : ""
        ));
        auditUserColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUser() != null ? data.getValue().getUser().getUsername() : "Anonyme"
        ));
        auditActionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAction().name()));
        auditDetailsColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetails()));

        auditTable.setItems(auditList);
    }

    public void loadData() {
        try {
            List<User> users = adminService.getAllUsers();
            userList.setAll(users);

            List<AuditLog> logs = adminService.getRecentAuditLogs(50);
            auditList.setAll(logs);
        } catch (Exception e) {
            SceneManager.showError("Erreur Administration", e.getMessage());
        }
    }
}

