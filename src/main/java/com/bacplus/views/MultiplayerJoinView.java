package com.bacplus.views;

import com.bacplus.controllers.GameSessionDAO;
import com.bacplus.controllers.MultiplayerController;
import com.bacplus.models.GameSession;
import com.bacplus.utils.MultiplayerGameState;
import com.bacplus.utils.ThemeManager;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;
import java.util.Random;

public class MultiplayerJoinView {

    private StackPane root;
    private Scene scene;
    private Stage stage;
    private MultiplayerController multiplayerController;
    private GameSessionDAO gameSessionDAO;

    public MultiplayerJoinView(Stage stage) {
        this.stage = stage;
        this.multiplayerController = new MultiplayerController();
        this.gameSessionDAO = new GameSessionDAO();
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
        VBox mainContainer = new VBox(30);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(80, 50, 50, 50));
        mainContainer.setMaxWidth(600);

        Text title = new Text("REJOINDRE UNE PARTIE");
        title.getStyleClass().add("subtitle-text");
        title.setFont(Font.font("Arial Black", 28));

        // Room Code Input
        VBox inputBox = new VBox(15);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.getStyleClass().add("content-container");
        inputBox.setPadding(new Insets(40));

        Text inputLabel = new Text("ENTREZ LE CODE DE LA SALLE");
        inputLabel.getStyleClass().add("subtitle-text");
        inputLabel.setFont(Font.font("Arial Black", 16));
        inputLabel.setFill(javafx.scene.paint.Color.WHITE);

        TextField roomCodeField = new TextField();
        roomCodeField.setPromptText("Ex: ABC123");
        roomCodeField.setMaxWidth(300);
        roomCodeField.getStyleClass().add("game-input");
        roomCodeField.setFont(Font.font("Arial", 24));
        roomCodeField.setAlignment(Pos.CENTER);
        roomCodeField.setStyle(roomCodeField.getStyle() + "; -fx-text-fill: white; -fx-font-size: 24px;");

        // Convert to uppercase as user types
        roomCodeField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(newVal.toUpperCase())) {
                roomCodeField.setText(newVal.toUpperCase());
            }
        });

        inputBox.getChildren().addAll(inputLabel, roomCodeField);

        // Buttons
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button joinBtn = createStyledButton("REJOINDRE", "success", "✅");
        joinBtn.setOnAction(e -> handleJoinRoom(roomCodeField.getText().trim()));

        Button backBtn = createStyledButton("RETOUR", "info", "⬅");
        backBtn.setOnAction(e -> goBack());

        buttonBox.getChildren().addAll(backBtn, joinBtn);

        mainContainer.getChildren().addAll(title, inputBox, buttonBox);
        root.getChildren().add(mainContainer);

        scene = new Scene(root);

        // Focus on text field
        roomCodeField.requestFocus();
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "J", "R" };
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

    private void handleJoinRoom(String roomCode) {
        if (roomCode.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Attention");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez entrer un code de salle.");
            alert.showAndWait();
            return;
        }

        try {
            GameSession session = multiplayerController.joinGameRoom(roomCode);

            if (session == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText("Salle introuvable");
                alert.setContentText("Le code \"" + roomCode
                        + "\" ne correspond à aucune salle active.\nVérifiez le code et réessayez.");
                alert.showAndWait();
                return;
            }

            // Reload session to get full data
            session = gameSessionDAO.getGameSessionById(session.getId());

            // Load categories selected by player 1
            List<com.bacplus.models.Category> categories = multiplayerController.getCategoriesFromSession(session);

            System.out.println("Player 2 joining - loaded " + categories.size() + " categories from session");

            // Store in game state
            MultiplayerGameState gameState = MultiplayerGameState.getInstance();
            gameState.setCurrentSession(session);
            gameState.setPlayerNumber(2); // Joiner is player 2
            gameState.setDifficulty(session.getDifficulty());
            gameState.setSelectedCategories(categories); // Use player 1's categories

            // Start the game
            multiplayerController.startGame(session);

            // Navigate directly to game view (both players start playing)
            MultiplayerGameView gameView = new MultiplayerGameView(stage);
            stage.setScene(gameView.getScene());

        } catch (Exception ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur lors de la connexion");
            alert.setContentText("Détails: " + ex.getMessage());
            alert.showAndWait();
        }
    }

    private void goBack() {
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
