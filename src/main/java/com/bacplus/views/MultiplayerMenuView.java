package com.bacplus.views;

import com.bacplus.utils.ThemeManager;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

public class MultiplayerMenuView {

    private StackPane root;
    private Scene scene;
    private Stage stage;

    public MultiplayerMenuView(Stage stage) {
        this.stage = stage;
        initializeComponents();
        stage.setMaximized(true);
    }

    private void initializeComponents() {
        root = new StackPane();
        root.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        ThemeManager.applyTheme(root);

        // Background
        Pane backgroundPane = new Pane();
        backgroundPane.setPickOnBounds(false);
        javafx.geometry.Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        backgroundPane.setPrefSize(screenBounds.getWidth(), screenBounds.getHeight());
        addFloatingBackground(backgroundPane);
        root.getChildren().add(backgroundPane);
        StackPane.setAlignment(backgroundPane, Pos.TOP_LEFT);

        // Main Content
        VBox mainContainer = new VBox(40);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(80, 50, 50, 50));

        Text title = new Text("MODE MULTIJOUEUR");
        title.getStyleClass().add("subtitle-text");
        title.setFont(Font.font("Arial Black", 32));

        // Menu Cards
        HBox cardContainer = new HBox(40);
        cardContainer.setAlignment(Pos.CENTER);

        Pane createCard = createMenuCard("CRÉER UNE PARTIE", "Générer un code de salle", "🎮", this::handleCreateGame);
        Pane joinCard = createMenuCard("REJOINDRE UNE PARTIE", "Entrer un code de salle", "🔗", this::handleJoinGame);

        cardContainer.getChildren().addAll(createCard, joinCard);

        // Back Button
        Button backBtn = createStyledButton("RETOUR AU MENU", "info", "⬅");
        backBtn.setOnAction(e -> goBack());

        mainContainer.getChildren().addAll(title, cardContainer, backBtn);
        root.getChildren().add(mainContainer);

        scene = new Scene(root);
    }

    private Pane createMenuCard(String titleText, String subtitleText, String icon, Runnable action) {
        StackPane cardContainer = new StackPane();
        cardContainer.setPrefSize(320, 240);

        // Background styling pane
        StackPane cardBg = new StackPane();
        cardBg.getStyleClass().add("menu-card");

        // Content container
        VBox content = new VBox(15);
        content.setAlignment(Pos.CENTER);
        content.setMouseTransparent(true);

        Text iconText = new Text(icon);
        iconText.setFont(Font.font("Arial", 48));
        iconText.getStyleClass().add("menu-card-title");

        Text title = new Text(titleText);
        title.setFont(Font.font("Arial Black", 20));
        title.getStyleClass().add("menu-card-title");

        Text subtitle = new Text(subtitleText);
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setWrappingWidth(280);
        subtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        subtitle.getStyleClass().add("menu-card-desc");

        content.getChildren().addAll(iconText, title, subtitle);

        cardContainer.getChildren().addAll(cardBg, content);

        // Interactions
        cardContainer.setOnMouseClicked(e -> action.run());
        cardContainer.setCursor(javafx.scene.Cursor.HAND);

        // Hover animation
        javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(Duration.millis(200), cardBg);
        cardContainer.setOnMouseEntered(e -> {
            st.setToX(1.05);
            st.setToY(1.05);
            st.playFromStart();
        });
        cardContainer.setOnMouseExited(e -> {
            st.setToX(1.0);
            st.setToY(1.0);
            st.playFromStart();
        });

        return cardContainer;
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "M", "P" };
        double[][] positions = {
                { 50, 200 }, // Top Left
                { 1100, 200 } // Top Right
        };

        for (int i = 0; i < letters.length; i++) {
            Text letterNode = new Text(letters[i]);
            letterNode.setFont(Font.font("Arial Black", 150));
            letterNode.getStyleClass().add("floating-letter");
            letterNode.setX(positions[i][0]);
            letterNode.setY(positions[i][1]);
            backgroundPane.getChildren().add(letterNode);
        }

        for (int i = 0; i < 10; i++) {
            Circle circle = new Circle(rand.nextInt(60) + 20);
            circle.getStyleClass().add("floating-shape");
            circle.setLayoutX(rand.nextInt(1920));
            circle.setLayoutY(rand.nextInt(1080));
            backgroundPane.getChildren().add(circle);

            TranslateTransition tt = new TranslateTransition(Duration.seconds(rand.nextInt(20) + 15), circle);
            tt.setByX(rand.nextInt(200) - 100);
            tt.setByY(rand.nextInt(200) - 100);
            tt.setAutoReverse(true);
            tt.setCycleCount(TranslateTransition.INDEFINITE);
            tt.play();
        }
    }

    private void handleCreateGame() {
        // Navigate to category selection for multiplayer
        MultiplayerCategorySelectionView selectionView = new MultiplayerCategorySelectionView(stage);
        stage.setScene(selectionView.getScene());
    }

    private void handleJoinGame() {
        // Navigate to join game view
        MultiplayerJoinView joinView = new MultiplayerJoinView(stage);
        stage.setScene(joinView.getScene());
    }

    private void goBack() {
        MainMenuView mainMenu = new MainMenuView(stage);
        stage.setScene(mainMenu.getScene());
        stage.setMaximized(false);
        stage.setMaximized(true);
    }

    public Scene getScene() {
        return scene;
    }

    private Button createStyledButton(String text, String type, String icon) {
        Button btn = new Button();
        btn.getStyleClass().add("menu-button");
        btn.getStyleClass().add("btn-" + type);

        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, 10, 0, 10));

        Text iconText = new Text(icon);
        iconText.setStyle("-fx-fill: white; -fx-font-size: 18px;");

        Text labelText = new Text(text);
        labelText.setStyle("-fx-fill: white; -fx-font-weight: bold;");

        content.getChildren().addAll(iconText, labelText);
        btn.setGraphic(content);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setMinWidth(200);

        return btn;
    }
}
