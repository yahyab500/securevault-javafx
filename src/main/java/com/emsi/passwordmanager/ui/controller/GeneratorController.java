package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.service.PasswordGeneratorService;
import com.emsi.passwordmanager.service.PasswordStrengthService;
import com.emsi.passwordmanager.ui.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

/**
 * Contrôleur du générateur et testeur de mots de passe (F8, F9).
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class GeneratorController {

    @FXML
    private TextField passwordOutput;

    @FXML
    private Slider lengthSlider;

    @FXML
    private Label lengthValueLabel;

    @FXML
    private CheckBox upperCheck;

    @FXML
    private CheckBox lowerCheck;

    @FXML
    private CheckBox digitsCheck;

    @FXML
    private CheckBox symbolsCheck;

    @FXML
    private CheckBox excludeAmbiguousCheck;

    @FXML
    private ProgressBar strengthBar;

    @FXML
    private Label strengthLevelLabel;

    @FXML
    private Label entropyLabel;

    @FXML
    private Label feedbackLabel;

    private final PasswordGeneratorService generatorService;
    private final PasswordStrengthService strengthService;

    public GeneratorController() {
        this.generatorService = new PasswordGeneratorService();
        this.strengthService = new PasswordStrengthService();
    }

    @FXML
    public void initialize() {
        lengthSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int length = newVal.intValue();
            lengthValueLabel.setText(String.valueOf(length));
            generateAndAnalyze();
        });

        // Détection de modification en direct du texte tapé manuellement par l'utilisateur
        passwordOutput.textProperty().addListener((obs, oldVal, newVal) -> updateAnalysis(newVal));

        upperCheck.setOnAction(e -> generateAndAnalyze());
        lowerCheck.setOnAction(e -> generateAndAnalyze());
        digitsCheck.setOnAction(e -> generateAndAnalyze());
        symbolsCheck.setOnAction(e -> generateAndAnalyze());
        excludeAmbiguousCheck.setOnAction(e -> generateAndAnalyze());

        // Génération initiale
        generateAndAnalyze();
    }

    @FXML
    public void generateAndAnalyze() {
        int length = (int) lengthSlider.getValue();
        boolean upper = upperCheck.isSelected();
        boolean lower = lowerCheck.isSelected();
        boolean digits = digitsCheck.isSelected();
        boolean symbols = symbolsCheck.isSelected();
        boolean excludeAmbiguous = excludeAmbiguousCheck.isSelected();

        String generated = generatorService.generatePassword(length, upper, lower, digits, symbols, excludeAmbiguous);
        passwordOutput.setText(generated);
    }

    private void updateAnalysis(String password) {
        if (password == null || password.isEmpty()) {
            strengthBar.setProgress(0);
            strengthLevelLabel.setText("Aucun mot de passe");
            entropyLabel.setText("0.0 bits");
            feedbackLabel.setText("");
            return;
        }

        var result = strengthService.analyze(password);

        strengthBar.setProgress(result.getScore() / 100.0);
        strengthBar.setStyle("-fx-accent: " + result.getLevel().getColorHex() + ";");
        strengthLevelLabel.setText(result.getLevel().getLabel() + " (" + result.getScore() + "/100)");
        strengthLevelLabel.setStyle("-fx-background-color: " + result.getLevel().getColorHex() + 
                                    "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 12; -fx-background-radius: 12px;");

        entropyLabel.setText("Entropie de Shannon : " + result.getEntropyBits() + " bits");

        if (result.getSuggestions().isEmpty()) {
            feedbackLabel.setText("✅ Excellent mot de passe ! Conforme aux plus hauts standards.");
            feedbackLabel.setStyle("-fx-text-fill: #2ecc71;");
        } else {
            feedbackLabel.setText("💡 Recommandation : " + String.join(" • ", result.getSuggestions()));
            feedbackLabel.setStyle("-fx-text-fill: #e67e22;");
        }
    }

    @FXML
    private void handleCopy() {
        String pwd = passwordOutput.getText();
        if (pwd != null && !pwd.isBlank()) {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(pwd);
            clipboard.setContent(content);
            SceneManager.showInfo("Copié !", "Mot de passe copié dans le presse-papiers.");
        }
    }
}

