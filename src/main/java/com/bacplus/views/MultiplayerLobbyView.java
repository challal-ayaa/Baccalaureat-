package com.bacplus.views;

import com.bacplus.controllers.GameSessionDAO;
import com.bacplus.controllers.MultiplayerController;
import com.bacplus.models.GameSession;
import com.bacplus.utils.MultiplayerGameState;
import com.bacplus.utils.ThemeManager;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class MultiplayerLobbyView {

    private StackPane root;
    private Scene scene;
    private Stage stage;
    private MultiplayerGameState gameState;
    private MultiplayerController multiplayerController;
    private GameSessionDAO gameSessionDAO;
    private Timer checkTimer;

    public MultiplayerLobbyView(Stage stage) {
        this.stage = stage;
        this.gameState = MultiplayerGameState.getInstance();
        this.multiplayerController = new MultiplayerController();
        this.gameSessionDAO = new GameSessionDAO();
        initializeComponents();
        startCheckingForPlayer2();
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
        mainContainer.setMaxWidth(700);

        Text title = new Text("SALLE CRÉÉE !");
        title.getStyleClass().add("subtitle-text");
        title.setFont(Font.font("Arial Black", 32));

        // Room Code Display
        VBox codeBox = new VBox(15);
        codeBox.setAlignment(Pos.CENTER);
        codeBox.getStyleClass().add("content-container");
        codeBox.setPadding(new Insets(40));

        Text codeLabel = new Text("CODE DE LA SALLE");
        codeLabel.getStyleClass().add("subtitle-text");
        codeLabel.setFont(Font.font("Arial Black", 16));
        codeLabel.setFill(javafx.scene.paint.Color.WHITE);

        GameSession session = gameState.getCurrentSession();
        Text roomCodeText = new Text(session.getRoomCode());
        roomCodeText.setFont(Font.font("Arial Black", 60));
        roomCodeText.setFill(javafx.scene.paint.Color.web("#f1c40f"));
        roomCodeText.getStyleClass().add("title-text");

        Button copyBtn = new Button("📋 COPIER LE CODE");
        copyBtn.getStyleClass().add("menu-button");
        copyBtn.getStyleClass().add("btn-info");
        copyBtn.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(session.getRoomCode());
            clipboard.setContent(content);

            copyBtn.setText("✅ COPIÉ !");
            Timer timer = new Timer();
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    Platform.runLater(() -> copyBtn.setText("📋 COPIER LE CODE"));
                }
            }, 2000);
        });

        codeBox.getChildren().addAll(codeLabel, roomCodeText, copyBtn);

        // Waiting Status
        Text waitingText = new Text("⏳ En attente du joueur 2...");
        waitingText.getStyleClass().add("subtitle-text");
        waitingText.setFont(Font.font("Arial", 14));
        waitingText.setFill(javafx.scene.paint.Color.web("#3498db"));

        // Cancel Button
        Button cancelBtn = createStyledButton("ANNULER", "danger", "❌");
        cancelBtn.setOnAction(e -> handleCancel());

        mainContainer.getChildren().addAll(title, codeBox, waitingText, cancelBtn);
        root.getChildren().add(mainContainer);

        scene = new Scene(root);
    }

    private void startCheckingForPlayer2() {
        checkTimer = new Timer(true);
        checkTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // Reload session from database to check if player 2 joined
                GameSession currentSession = gameState.getCurrentSession();
                if (currentSession != null) {
                    GameSession updatedSession = gameSessionDAO.getGameSessionById(currentSession.getId());

                    if (updatedSession != null && "IN_PROGRESS".equals(updatedSession.getStatus())) {
                        Platform.runLater(() -> {
                            checkTimer.cancel();
                            // Update game state with fresh session
                            gameState.setCurrentSession(updatedSession);
                            // Navigate to game view
                            MultiplayerGameView gameView = new MultiplayerGameView(stage);
                            stage.setScene(gameView.getScene());
                        });
                    }
                }
            }
        }, 1000, 1000); // Check every second
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "L", "W" };
        double[][] positions = {
                { 50, 200 },
                { 1100, 200 }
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

    private void handleCancel() {
        if (checkTimer != null) {
            checkTimer.cancel();
        }

        MultiplayerMenuView multiMenu = new MultiplayerMenuView(stage);
        stage.setScene(multiMenu.getScene());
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
