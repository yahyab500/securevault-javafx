package com.emsi.passwordmanager.ui.controller;

import com.emsi.passwordmanager.model.User;
import com.emsi.passwordmanager.service.DashboardService;
import com.emsi.passwordmanager.service.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * Contrôleur du Tableau de Bord de Sécurité et Statistiques (F12).
 * Responsable : Rayan Sdaq (Membre 3 - Interface, Outils & Tableau de bord)
 */
public class DashboardController {

    @FXML
    private Label totalEntriesLabel;

    @FXML
    private Label weakCountLabel;

    @FXML
    private Label duplicateCountLabel;

    @FXML
    private Label expiredCountLabel;

    @FXML
    private Label healthScoreLabel;

    @FXML
    private ProgressBar healthScoreBar;

    @FXML
    private PieChart categoryPieChart;

    @FXML
    private VBox recommendationsBox;

    private final DashboardService dashboardService;

    public DashboardController() {
        this.dashboardService = new DashboardService();
    }

    @FXML
    public void initialize() {
        refreshDashboard();
    }

    public void refreshDashboard() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user == null) return;

        var stats = dashboardService.computeStats(user.getId());

        totalEntriesLabel.setText(String.valueOf(stats.getTotalEntries()));
        weakCountLabel.setText(String.valueOf(stats.getWeakCount()));
        duplicateCountLabel.setText(String.valueOf(stats.getDuplicateCount()));
        expiredCountLabel.setText(String.valueOf(stats.getExpiredCount()));

        double health = stats.getSecurityHealthScore();
        healthScoreLabel.setText(health + "%");
        healthScoreBar.setProgress(health / 100.0);

        if (health >= 80) {
            healthScoreBar.setStyle("-fx-accent: #2ecc71;");
            healthScoreLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold; -fx-font-size: 20px;");
        } else if (health >= 50) {
            healthScoreBar.setStyle("-fx-accent: #f1c40f;");
            healthScoreLabel.setStyle("-fx-text-fill: #f1c40f; -fx-font-weight: bold; -fx-font-size: 20px;");
        } else {
            healthScoreBar.setStyle("-fx-accent: #e74c3c;");
            healthScoreLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 20px;");
        }

        // Graphique circulaire (PieChart)
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Map.Entry<String, Long> entry : stats.getCategoryDistribution().entrySet()) {
            pieData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
        }
        categoryPieChart.setData(pieData);
        categoryPieChart.setLegendVisible(true);

        // Recommandations
        recommendationsBox.getChildren().clear();
        if (stats.getWeakCount() > 0) {
            recommendationsBox.getChildren().add(createRecommendation("🔴 Vous avez " + stats.getWeakCount() + " mot(s) de passe faible(s). Utilisez le générateur pour les renforcer."));
        }
        if (stats.getDuplicateCount() > 0) {
            recommendationsBox.getChildren().add(createRecommendation("🟠 " + stats.getDuplicateCount() + " mot(s) de passe sont réutilisés. La règle F10 interdit la réutilisation d'un même secret."));
        }
        if (stats.getExpiredCount() > 0) {
            recommendationsBox.getChildren().add(createRecommendation("🟡 " + stats.getExpiredCount() + " mot(s) de passe ont dépassé leur date de validité. Pensez à les renouveler."));
        }
        if (stats.getWeakCount() == 0 && stats.getDuplicateCount() == 0 && stats.getExpiredCount() == 0) {
            recommendationsBox.getChildren().add(createRecommendation("🟢 Excellent travail ! Aucun risque de sécurité détecté sur votre coffre."));
        }
    }

    private Label createRecommendation(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 4 0;");
        return label;
    }
}

