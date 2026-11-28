package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.model.Category;
import com.emsi.passwordmanager.model.Credential;
import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.service.CategoryService;
import com.emsi.passwordmanager.service.UserSession;
import com.emsi.passwordmanager.service.VaultService;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Contrôleur de l'écran du coffre-fort (F4 CRUD, F5 Catégories, Version 2 Presse-papiers).
 * Responsable : Yahya Boujabit (Membre 2 - Données & Logique Métier)
 */
public class VaultController {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<Category> categoryFilter;

    @FXML
    private TableView<Credential> credentialTable;

    @FXML
    private TableColumn<Credential, String> titleColumn;

    @FXML
    private TableColumn<Credential, String> loginColumn;

    @FXML
    private TableColumn<Credential, String> categoryColumn;

    @FXML
    private TableColumn<Credential, String> urlColumn;

    @FXML
    private TableColumn<Credential, String> lastModifiedColumn;

    @FXML
    private TableColumn<Credential, String> statusColumn;

    @FXML
    private TableColumn<Credential, Void> actionsColumn;

    private final VaultService vaultService;
    private final CategoryService categoryService;
    private final ObservableList<Credential> credentialList = FXCollections.observableArrayList();

    public VaultController() {
        this.vaultService = new VaultService();
        this.categoryService = new CategoryService();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadCategories();
        loadCredentials();

        // Écouteur pour la recherche en direct (V2)
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterCredentials());
        categoryFilter.valueProperty().addListener((obs, oldVal, newVal) -> filterCredentials());
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));
        loginColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLogin()));
        categoryColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCategory() != null ? data.getValue().getCategory().getName() : "Non classé"
        ));
        urlColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUrl() != null ? data.getValue().getUrl() : ""
        ));
        lastModifiedColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getLastModified() != null ? data.getValue().getLastModified().toLocalDate().toString() : ""
        ));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().isExpired() ? "⚠️ Expiré" : "✅ Valide"
        ));

        // Colonne d'actions (Voir secret, Copier, Modifier, Supprimer)
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button viewBtn = new Button("👁️");
            private final Button copyBtn = new Button("📋");
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");
            private final HBox pane = new HBox(6, viewBtn, copyBtn, editBtn, deleteBtn);

            {
                viewBtn.setStyle("-fx-background-color: #34495e; -fx-padding: 4 8;");
                copyBtn.setStyle("-fx-background-color: #27ae60; -fx-padding: 4 8;");
                editBtn.setStyle("-fx-background-color: #f39c12; -fx-padding: 4 8;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-padding: 4 8;");

                viewBtn.setOnAction(e -> {
                    Credential item = getTableRow().getItem();
                    if (item != null) handleRevealPassword(item);
                });
                copyBtn.setOnAction(e -> {
                    Credential item = getTableRow().getItem();
                    if (item != null) handleCopyPassword(item);
                });
                editBtn.setOnAction(e -> {
                    Credential item = getTableRow().getItem();
                    if (item != null) handleEditCredential(item);
                });
                deleteBtn.setOnAction(e -> {
                    Credential item = getTableRow().getItem();
                    if (item != null) handleDeleteCredential(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        credentialTable.setItems(credentialList);
    }

    private void loadCategories() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user != null) {
            List<Category> categories = categoryService.getUserCategories(user.getId());
            categoryFilter.getItems().clear();
            categoryFilter.getItems().add(null); // Option "Toutes les catégories"
            categoryFilter.getItems().addAll(categories);
            categoryFilter.setPromptText("Toutes les catégories");
        }
    }

    private void loadCredentials() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user != null) {
            List<Credential> list = vaultService.getUserCredentials(user.getId());
            credentialList.setAll(list);
        }
    }

    private void filterCredentials() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user == null) return;

        String keyword = searchField.getText();
        Category selectedCategory = categoryFilter.getValue();

        List<Credential> filtered;
        if (selectedCategory != null) {
            filtered = vaultService.getCredentialsByCategory(user.getId(), selectedCategory.getId());
            if (keyword != null && !keyword.isBlank()) {
                String kw = keyword.toLowerCase().trim();
                filtered = filtered.stream()
                        .filter(c -> c.getTitle().toLowerCase().contains(kw) || c.getLogin().toLowerCase().contains(kw))
                        .toList();
            }
        } else {
            filtered = vaultService.searchCredentials(user.getId(), keyword);
        }
        credentialList.setAll(filtered);
    }

    @FXML
    private void handleAddCredential() {
        showCredentialDialog(null);
    }

    private void handleEditCredential(Credential cred) {
        showCredentialDialog(cred);
    }

    private void handleRevealPassword(Credential cred) {
        try {
            String plain = vaultService.decryptCredentialPassword(cred);
            SceneManager.showInfo("Mot de passe déchiffré", "Entrée : " + cred.getTitle() + "\nMot de passe : " + plain);
        } catch (Exception e) {
            SceneManager.showError("Erreur", "Impossible de déchiffrer le mot de passe : " + e.getMessage());
        }
    }

    private void handleCopyPassword(Credential cred) {
        try {
            String plain = vaultService.decryptCredentialPassword(cred);
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(plain);
            clipboard.setContent(content);

            SceneManager.showInfo("Copié !", "Mot de passe copié dans le presse-papiers.\nIl sera automatiquement effacé dans 30 secondes (V2).");

            // Règle Version 2 : Effacement du presse-papiers après 30 secondes
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    javafx.application.Platform.runLater(() -> {
                        Clipboard current = Clipboard.getSystemClipboard();
                        if (plain.equals(current.getString())) {
                            current.clear();
                        }
                    });
                }
            }, 30_000);

        } catch (Exception e) {
            SceneManager.showError("Erreur", "Impossible de copier le secret : " + e.getMessage());
        }
    }

    private void handleDeleteCredential(Credential cred) {
        if (SceneManager.showConfirmation("Suppression", "Supprimer définitivement l'entrée '" + cred.getTitle() + "' ?")) {
            try {
                vaultService.deleteCredential(cred.getId());
                loadCredentials();
            } catch (Exception e) {
                SceneManager.showError("Erreur", e.getMessage());
            }
        }
    }

    private void showCredentialDialog(Credential existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter un Identifiant" : "Modifier l'Identifiant");

        TextField titleField = new TextField(existing != null ? existing.getTitle() : "");
        TextField loginField = new TextField(existing != null ? existing.getLogin() : "");
        PasswordField secretField = new PasswordField();
        secretField.setPromptText(existing != null ? "Laisser vide pour ne pas modifier" : "Mot de passe fort");
        TextField urlField = new TextField(existing != null && existing.getUrl() != null ? existing.getUrl() : "");
        TextArea notesArea = new TextArea(existing != null && existing.getNotes() != null ? existing.getNotes() : "");
        notesArea.setPrefRowCount(3);

        ComboBox<Category> categoryBox = new ComboBox<>();
        User user = UserSession.getInstance().getCurrentUser();
        if (user != null) {
            categoryBox.getItems().setAll(categoryService.getUserCategories(user.getId()));
            if (existing != null && existing.getCategory() != null) {
                categoryBox.setValue(existing.getCategory());
            }
        }

        Spinner<Integer> daysSpinner = new Spinner<>(30, 365, 90, 30);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        grid.add(new Label("Titre :"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Identifiant (login) :"), 0, 1);
        grid.add(loginField, 1, 1);
        grid.add(new Label("Mot de passe :"), 0, 2);
        grid.add(secretField, 1, 2);
        grid.add(new Label("Catégorie :"), 0, 3);
        grid.add(categoryBox, 1, 3);
        grid.add(new Label("URL :"), 0, 4);
        grid.add(urlField, 1, 4);
        grid.add(new Label("Expiration (jours) :"), 0, 5);
        grid.add(daysSpinner, 1, 5);
        grid.add(new Label("Notes :"), 0, 6);
        grid.add(notesArea, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Long catId = categoryBox.getValue() != null ? categoryBox.getValue().getId() : null;
                int expDays = daysSpinner.getValue();

                if (existing == null) {
                    vaultService.createCredential(titleField.getText(), loginField.getText(), secretField.getText(),
                            urlField.getText(), notesArea.getText(), catId, expDays);
                } else {
                    vaultService.updateCredential(existing.getId(), titleField.getText(), loginField.getText(), secretField.getText(),
                            urlField.getText(), notesArea.getText(), catId, expDays);
                }
                loadCredentials();
            } catch (Exception e) {
                SceneManager.showError("Erreur d'enregistrement", e.getMessage());
            }
        }
    }
}

