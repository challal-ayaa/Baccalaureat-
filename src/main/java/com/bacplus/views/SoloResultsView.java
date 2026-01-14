package com.bacplus.views;

import com.bacplus.models.Category;
import com.bacplus.utils.ThemeManager;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class SoloResultsView {
    private StackPane root;
    private Scene scene;
    private Stage stage;
    private List<Category> selectedCategories;
    private Map<String, Object[]> detailedResults;

    public SoloResultsView(Stage stage, long validCount, int totalCategories, List<Category> categories,
            Map<String, Object[]> detailedResults) {
        this.stage = stage;
        this.selectedCategories = categories;
        this.detailedResults = detailedResults;
        initializeComponents(validCount, totalCategories);
        stage.setMaximized(true);
    }

    private void initializeComponents(long validCount, int totalCategories) {
        root = new StackPane();
        root.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        ThemeManager.applyTheme(root);

        // Background
        Pane backgroundPane = new Pane();
        addFloatingBackground(backgroundPane);
        root.getChildren().add(backgroundPane);

        VBox mainLayout = new VBox(30);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(40));

        double percentage = (double) validCount / totalCategories;
        int score = (int) validCount * 10;

        // Header Section
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);

        Text resultTitle = new Text(percentage >= 0.6 ? "FÉLICITATIONS ! 🎉" : "BIEN ESSAYÉ ! 💪");
        resultTitle.setFont(Font.font("Arial Black", 50));
        resultTitle.getStyleClass().add("title-text");

        Text resultSubtitle = new Text(percentage >= 0.6 ? "Excellent travail ! Vous maîtrisez le sujet."
                : "Encore un petit effort pour atteindre les 60 % !");
        resultSubtitle.setFont(Font.font("Segoe UI", 18));
        resultSubtitle.getStyleClass().add("subtitle-text");

        headerBox.getChildren().addAll(resultTitle, resultSubtitle);

        // Content HBox (Left: Stats, Right: Word List)
        HBox contentBox = new HBox(40);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setMaxWidth(1100);

        // Left: Stats Card
        VBox leftSide = new VBox(30);
        leftSide.setAlignment(Pos.CENTER);

        VBox statsCard = new VBox(30);
        statsCard.setAlignment(Pos.CENTER);
        statsCard.getStyleClass().add("content-container");
        statsCard.setMinWidth(400);
        statsCard.setPadding(new Insets(40));

        statsCard.getChildren().addAll(
                createStatItem("MOTS VALIDES", validCount + " / " + totalCategories),
                createStatItem("SCORE TOTAL", score + " PTS"));

        // Action Buttons
        VBox buttonBox = new VBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button playAgainBtn = createStyledButton("REJOUER", "success", "🔄");
        playAgainBtn.setOnAction(e -> handlePlayAgain());

        Button mainMenuBtn = createStyledButton("MENU PRINCIPAL", "info", "🏠");
        mainMenuBtn.setOnAction(e -> handleMainMenu());

        buttonBox.getChildren().addAll(playAgainBtn, mainMenuBtn);
        leftSide.getChildren().addAll(statsCard, buttonBox);

        // Right: Detailed Word List
        VBox rightSide = new VBox(15);
        rightSide.getStyleClass().add("content-container");
        rightSide.setMinWidth(550);
        rightSide.setPadding(new Insets(25));

        Label listTitle = new Label("DÉTAIL DES RÉPONSES");
        listTitle.setFont(Font.font("Arial Black", 16));
        listTitle.getStyleClass().add("game-category-label");

        VBox listContent = new VBox(10);
        for (Map.Entry<String, Object[]> entry : detailedResults.entrySet()) {
            listContent.getChildren().add(
                    createWordResultRow(entry.getKey(), (String) entry.getValue()[0], (Boolean) entry.getValue()[1]));
        }

        ScrollPane scrollPane = new ScrollPane(listContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        scrollPane.getStyleClass().add("category-scroll");

        rightSide.getChildren().addAll(listTitle, scrollPane);

        contentBox.getChildren().addAll(leftSide, rightSide);

        mainLayout.getChildren().addAll(headerBox, contentBox);
        root.getChildren().add(mainLayout);

        // Animations
        playEntryAnimations(headerBox, leftSide, rightSide);

        scene = new Scene(root, 1200, 800);
    }

    private HBox createWordResultRow(String category, String word, boolean isValid) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 15, 10, 15));
        row.getStyleClass().add("hud-item"); // Reuse HUD styling for glass effect rows

        Text icon = new Text(isValid ? "✅" : "❌");

        VBox info = new VBox(2);
        Text catText = new Text(category.toUpperCase());
        catText.setFont(Font.font("Arial Black", 10));
        catText.getStyleClass().add("accent-text-theme");

        Text wordText = new Text(word.isEmpty() ? "(Pas de réponse)" : word);
        wordText.setFont(Font.font("Segoe UI Bold", 16));
        wordText.getStyleClass().add("accent-text-theme");

        info.getChildren().addAll(catText, wordText);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(icon, info, spacer);
        return row;
    }

    private VBox createStatItem(String label, String value) {
        VBox item = new VBox(10);
        item.setAlignment(Pos.CENTER);

        Text labelText = new Text(label);
        labelText.setFont(Font.font("Arial Black", 14));
        labelText.getStyleClass().add("accent-text-theme");

        Text valueText = new Text(value);
        valueText.setFont(Font.font("Arial Black", 42));
        valueText.getStyleClass().add("accent-text-theme");

        item.getChildren().addAll(labelText, valueText);
        return item;
    }

    private void handlePlayAgain() {
        SoloCategorySelectionView selection = new SoloCategorySelectionView(stage);
        stage.setScene(selection.getScene());
        stage.setMaximized(false);
        stage.setMaximized(true);
    }

    private void handleMainMenu() {
        MainMenuView main = new MainMenuView(stage);
        stage.setScene(main.getScene());
        stage.setMaximized(false);
        stage.setMaximized(true);
    }

    private Button createStyledButton(String text, String type, String icon) {
        Button btn = new Button();
        btn.getStyleClass().add("menu-button");
        btn.getStyleClass().add("btn-" + type);

        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(10, 20, 10, 20));

        Text iconText = new Text(icon);
        iconText.setStyle("-fx-fill: white; -fx-font-size: 20px;");

        Text labelText = new Text(text);
        labelText.setStyle("-fx-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");

        content.getChildren().addAll(iconText, labelText);
        btn.setGraphic(content);
        btn.setMinWidth(350);

        return btn;
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        for (int i = 0; i < 15; i++) {
            Circle circle = new Circle(rand.nextInt(80) + 20);
            circle.getStyleClass().add("floating-shape");
            circle.setLayoutX(rand.nextInt(1200));
            circle.setLayoutY(rand.nextInt(800));
            backgroundPane.getChildren().add(circle);

            TranslateTransition tt = new TranslateTransition(Duration.seconds(rand.nextInt(20) + 15), circle);
            tt.setByX(rand.nextInt(200) - 100);
            tt.setByY(rand.nextInt(200) - 100);
            tt.setAutoReverse(true);
            tt.setCycleCount(TranslateTransition.INDEFINITE);
            tt.play();
        }
    }

    private void playEntryAnimations(VBox header, VBox left, VBox right) {
        header.setOpacity(0);
        header.setTranslateY(-30);
        left.setOpacity(0);
        left.setTranslateX(-50);
        right.setOpacity(0);
        right.setTranslateX(50);

        FadeTransition ftH = new FadeTransition(Duration.millis(800), header);
        ftH.setToValue(1);
        TranslateTransition ttH = new TranslateTransition(Duration.millis(800), header);
        ttH.setToY(0);

        FadeTransition ftL = new FadeTransition(Duration.millis(800), left);
        ftL.setDelay(Duration.millis(300));
        ftL.setToValue(1);
        TranslateTransition ttL = new TranslateTransition(Duration.millis(800), left);
        ttL.setDelay(Duration.millis(300));
        ttL.setToX(0);

        FadeTransition ftR = new FadeTransition(Duration.millis(800), right);
        ftR.setDelay(Duration.millis(500));
        ftR.setToValue(1);
        TranslateTransition ttR = new TranslateTransition(Duration.millis(800), right);
        ttR.setDelay(Duration.millis(500));
        ttR.setToX(0);

        new ParallelTransition(ftH, ttH).play();
        new ParallelTransition(ftL, ttL).play();
        new ParallelTransition(ftR, ttR).play();
    }

    public Scene getScene() {
        return scene;
    }
}
