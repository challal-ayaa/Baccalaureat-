package com.bacplus.views;

import com.bacplus.controllers.CategoryDAO;
import com.bacplus.models.Category;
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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class MultiplayerGameView {

    private StackPane root;
    private Scene scene;
    private Stage stage;
    private MultiplayerGameState gameState;
    private MultiplayerController multiplayerController;
    private CategoryDAO categoryDAO;
    private List<Category> selectedCategories;
    private GameSession session;
    private Map<Category, TextField> inputFields = new HashMap<>();
    private Button submitBtn;
    private Text timerText;
    private Timer gameTimer;
    private int remainingSeconds = 300; // 5 minutes = 300 seconds
    private boolean gameEnded = false;

    public MultiplayerGameView(Stage stage) {
        this.stage = stage;
        this.gameState = MultiplayerGameState.getInstance();
        this.multiplayerController = new MultiplayerController();
        this.categoryDAO = new CategoryDAO();
        this.session = gameState.getCurrentSession();

        // Load categories
        if (gameState.getSelectedCategories() != null) {
            this.selectedCategories = gameState.getSelectedCategories();
        } else {
            // If categories not in game state, load from database
            this.selectedCategories = categoryDAO.getAllCategories();
            if (this.selectedCategories.size() > 8) {
                this.selectedCategories = this.selectedCategories.subList(0, 8);
            }
        }

        initializeComponents();
        startTimer();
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

        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(60, 50, 60, 50));

        // Header: Room Code, Player Number, Letter, Timer
        HBox headerBox = new HBox(30);
        headerBox.setAlignment(Pos.CENTER);

        Text roomCodeLabel = new Text("Salle: " + session.getRoomCode());
        roomCodeLabel.getStyleClass().add("subtitle-text");
        roomCodeLabel.setFont(Font.font("Arial", 16));
        roomCodeLabel.setFill(Color.WHITE);

        Text playerLabel = new Text("Joueur " + gameState.getPlayerNumber());
        playerLabel.getStyleClass().add("subtitle-text");
        playerLabel.setFont(Font.font("Arial Black", 16));
        playerLabel.setFill(Color.web("#3498db"));

        headerBox.getChildren().addAll(roomCodeLabel, playerLabel);

        // Letter Display
        VBox letterBox = new VBox(5);
        letterBox.setAlignment(Pos.CENTER);

        Text letterLabel = new Text("LETTRE DU TOUR");
        letterLabel.getStyleClass().add("subtitle-text");
        letterLabel.setFont(Font.font("Arial Black", 14));

        StackPane letterContainer = new StackPane();
        letterContainer.setMinWidth(120);
        letterContainer.setMaxWidth(120);
        letterContainer.setMinHeight(80);
        letterContainer.setMaxHeight(80);
        letterContainer.setAlignment(Pos.CENTER);

        Text letterText = new Text(session.getGameLetter());
        letterText.setFont(Font.font("Arial Black", 60));
        letterText.setFill(Color.web("#f1c40f"));
        letterText.getStyleClass().add("title-text");

        letterContainer.getChildren().add(letterText);
        letterBox.getChildren().addAll(letterLabel, letterContainer);

        // Timer Display
        VBox timerBox = new VBox(5);
        timerBox.setAlignment(Pos.CENTER);

        Text timerLabel = new Text("TEMPS RESTANT");
        timerLabel.getStyleClass().add("subtitle-text");
        timerLabel.setFont(Font.font("Arial Black", 14));

        timerText = new Text("5:00");
        timerText.setFont(Font.font("Arial Black", 48));
        timerText.setFill(Color.web("#2ecc71"));
        timerText.getStyleClass().add("title-text");

        timerBox.getChildren().addAll(timerLabel, timerText);

        // Inputs Grid (4 per line)
        VBox gridContainer = new VBox(15);
        gridContainer.setAlignment(Pos.CENTER);
        gridContainer.setMaxWidth(1300);

        for (int i = 0; i < selectedCategories.size(); i += 4) {
            HBox row = new HBox(20);
            row.setAlignment(Pos.CENTER);

            for (int j = 0; j < 4 && (i + j) < selectedCategories.size(); j++) {
                Category cat = selectedCategories.get(i + j);
                row.getChildren().add(createInputBlock(cat));
            }
            gridContainer.getChildren().add(row);
        }

        // Action Buttons
        HBox buttonBox = new HBox(30);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));

        submitBtn = createStyledButton("SOUMETTRE MES RÉPONSES", "success", "✅");
        submitBtn.setOnAction(e -> handleSubmit());

        buttonBox.getChildren().add(submitBtn);

        mainLayout.getChildren().addAll(headerBox, letterBox, timerBox, gridContainer, buttonBox);

        ScrollPane mainScroll = new ScrollPane(mainLayout);
        mainScroll.setFitToWidth(true);
        mainScroll.setFitToHeight(true);
        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScroll.setPannable(true);
        mainScroll.getStyleClass().add("category-scroll");
        mainScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        root.getChildren().add(mainScroll);

        scene = new Scene(root);
    }

    private VBox createInputBlock(Category cat) {
        VBox block = new VBox(3);
        block.setAlignment(Pos.CENTER_LEFT);
        block.setPadding(new Insets(8, 12, 8, 12));
        block.getStyleClass().add("content-container");
        block.setMinWidth(240);

        Label catLabel = new Label(cat.getName().toUpperCase());
        catLabel.setFont(Font.font("Arial Black", 11));
        catLabel.getStyleClass().add("game-category-label");

        TextField input = new TextField();
        input.setPromptText("Saisir ici...");
        input.setPrefWidth(210);
        input.getStyleClass().add("game-input");

        inputFields.put(cat, input);
        block.getChildren().addAll(catLabel, input);
        return block;
    }

    private void startTimer() {
        gameTimer = new Timer(true);
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    if (remainingSeconds > 0 && !gameEnded) {
                        remainingSeconds--;
                        updateTimerDisplay();

                        // Change color when time is running out
                        if (remainingSeconds <= 60) {
                            timerText.setFill(Color.web("#e74c3c")); // Red
                        } else if (remainingSeconds <= 120) {
                            timerText.setFill(Color.web("#f39c12")); // Orange
                        }
                    } else if (remainingSeconds <= 0 && !gameEnded) {
                        // Time's up - auto submit
                        gameTimer.cancel();
                        handleSubmit();
                    }
                });
            }
        }, 1000, 1000); // Update every second
    }

    private void updateTimerDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        timerText.setText(String.format("%d:%02d", minutes, seconds));
    }

    private void handleSubmit() {
        System.out.println("=== HANDLE SUBMIT CALLED ===");
        System.err.println("=== HANDLE SUBMIT CALLED (ERROR STREAM) ===");

        if (gameEnded) {
            System.out.println("Game already ended, returning");
            return;
        }

        gameEnded = true;
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        submitBtn.setDisable(true);
        submitBtn.setText("RÉPONSES SOUMISES...");

        // Disable all input fields
        for (TextField field : inputFields.values()) {
            field.setDisable(true);
        }

        // Collect answers
        Map<Category, String> answers = new HashMap<>();
        for (Map.Entry<Category, TextField> entry : inputFields.entrySet()) {
            answers.put(entry.getKey(), entry.getValue().getText().trim());
        }

        System.out.println("Submitting answers for player " + (gameState.isPlayer1() ? "1" : "2"));

        // Submit answers
        multiplayerController.submitAnswers(session, answers, gameState.isPlayer1());

        // Show waiting message
        Alert waitAlert = new Alert(Alert.AlertType.INFORMATION);
        waitAlert.setTitle("Réponses soumises");
        waitAlert.setHeaderText("En attente de l'autre joueur...");
        waitAlert.setContentText(
                "Vos réponses ont été enregistrées.\nVeuillez patienter pendant que l'autre joueur termine.");

        // Start checking if both players have submitted
        Timer checkTimer = new Timer(true);
        checkTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    // Reload session from database using ID to get latest data
                    GameSession updatedSession = multiplayerController.getGameSessionById(session.getId());
                    if (updatedSession != null) {
                        String p1Answers = updatedSession.getPlayer1Answers();
                        String p2Answers = updatedSession.getPlayer2Answers();

                        System.out.println("Checking submissions - P1: " + (p1Answers != null ? "submitted" : "null") +
                                ", P2: " + (p2Answers != null ? "submitted" : "null"));

                        boolean bothSubmitted = p1Answers != null && p2Answers != null;

                        if (bothSubmitted) {
                            checkTimer.cancel();
                            System.out.println("Both players submitted! Starting score calculation...");

                            Platform.runLater(() -> {
                                waitAlert.close();

                                // Show calculating message
                                Alert calculatingAlert = new Alert(Alert.AlertType.INFORMATION);
                                calculatingAlert.setTitle("Validation en cours");
                                calculatingAlert.setHeaderText("Validation des réponses...");
                                calculatingAlert.setContentText(
                                        "Veuillez patienter pendant la validation des mots via Wikipedia.");
                                calculatingAlert.show();

                                // Calculate scores and navigate to results
                                multiplayerController.calculateScores(updatedSession, selectedCategories)
                                        .thenRun(() -> {
                                            Platform.runLater(() -> {
                                                calculatingAlert.close();
                                                System.out.println(
                                                        "Score calculation complete! Navigating to results...");

                                                // Update the game state with the latest session
                                                gameState.setCurrentSession(updatedSession);

                                                MultiplayerResultsView resultsView = new MultiplayerResultsView(stage);
                                                stage.setScene(resultsView.getScene());
                                            });
                                        })
                                        .exceptionally(ex -> {
                                            Platform.runLater(() -> {
                                                calculatingAlert.close();
                                                System.err.println("Error calculating scores: " + ex.getMessage());
                                                ex.printStackTrace();

                                                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                                                errorAlert.setTitle("Erreur");
                                                errorAlert.setHeaderText("Erreur lors du calcul des scores");
                                                errorAlert.setContentText(
                                                        "Une erreur s'est produite. Veuillez réessayer.");
                                                errorAlert.showAndWait();
                                            });
                                            return null;
                                        });
                            });
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error in check timer: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }, 2000, 2000); // Check every 2 seconds

        waitAlert.showAndWait();
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "G", "M" };
        double[][] positions = {
                { 50, 200 },
                { 800, 50 }
        };

        for (int i = 0; i < letters.length; i++) {
            Text letterNode = new Text(letters[i]);
            letterNode.setFont(Font.font("Arial Black", 150));
            letterNode.getStyleClass().add("floating-letter");
            letterNode.setX(positions[i][0]);
            letterNode.setY(positions[i][1]);
            backgroundPane.getChildren().add(letterNode);
        }

        for (int i = 0; i < 14; i++) {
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
        btn.setMinWidth(250);

        return btn;
    }
}
