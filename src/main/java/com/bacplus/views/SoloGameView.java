package com.bacplus.views;

import com.bacplus.controllers.WordDAO;
import com.bacplus.models.Category;
import com.bacplus.models.Word;
import com.bacplus.services.ValidationService;
import com.bacplus.utils.ThemeManager;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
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
import java.util.ArrayList;

public class SoloGameView {

    private StackPane root;
    private Scene scene;
    private Stage stage;
    private List<Category> selectedCategories;
    private String gameLetter;
    private Map<Category, TextField> inputFields = new HashMap<>();
    private ValidationService validationService = new ValidationService();
    private WordDAO wordDAO = new WordDAO();
    private Button validateBtn;

    public SoloGameView(Stage stage, List<Category> categories, String difficulty) {
        this.stage = stage;
        this.selectedCategories = categories; // Keep this line to initialize selectedCategories
        this.gameLetter = pickRandomLetter(difficulty);
        initializeComponents();
        stage.setMaximized(true);
    }

    private String pickRandomLetter(String level) {
        String letters;
        switch (level) {
            case "Facile":
                letters = "ABCDELMNST";
                break;
            case "Moyen":
                letters = "FGHIOPRV";
                break;
            case "Difficile":
                letters = "JKQUWX";
                break;
            case "Très difficile":
                letters = "YZ";
                break;
            default:
                letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        }
        Random rand = new Random();
        return String.valueOf(letters.charAt(rand.nextInt(letters.length())));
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

        VBox mainLayout = new VBox(30); // Reduced spacing
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(60, 50, 60, 50)); // Reduced vertical padding
        // Do NOT set pickOnBounds(false) here, we want it to capture scrolls
        // Do NOT set maxWidth here to ensure the whole width captures scroll events

        // Header: Letter Display
        VBox headerBox = new VBox(5); // Smaller spacing
        headerBox.setAlignment(Pos.CENTER);

        Text letterLabel = new Text("LETTRE DU TOUR");
        letterLabel.getStyleClass().add("subtitle-text");
        letterLabel.setFont(Font.font("Arial Black", 16)); // Smaller

        StackPane letterContainer = new StackPane();
        letterContainer.setMinWidth(150);
        letterContainer.setMaxWidth(150);
        letterContainer.setMinHeight(100);
        letterContainer.setMaxHeight(100);
        letterContainer.setAlignment(Pos.CENTER);

        Text letterText = new Text(gameLetter);
        letterText.setFont(Font.font("Arial Black", 80));
        letterText.setFill(Color.web("#f1c40f"));
        letterText.getStyleClass().add("title-text");
        letterText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        letterContainer.getChildren().add(letterText);
        headerBox.getChildren().addAll(letterLabel, letterContainer);

        // Inputs Grid (4 per line)
        VBox gridContainer = new VBox(15); // Reduced vertical line spacing
        gridContainer.setAlignment(Pos.CENTER);
        gridContainer.setMaxWidth(1300); // Slightly narrower

        for (int i = 0; i < selectedCategories.size(); i += 4) {
            HBox row = new HBox(20); // Reduced horizontal spacing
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

        Button stopBtn = createStyledButton("ABANDONNER", "danger", "🏳");
        stopBtn.setOnAction(e -> handleAbandon());

        validateBtn = createStyledButton("VALIDER MES RÉPONSES", "success", "✅");
        validateBtn.setOnAction(e -> handleValidation());

        buttonBox.getChildren().addAll(stopBtn, validateBtn);

        mainLayout.getChildren().addAll(headerBox, gridContainer, buttonBox);

        ScrollPane mainScroll = new ScrollPane(mainLayout);
        mainScroll.setFitToWidth(true);
        mainScroll.setFitToHeight(true);
        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScroll.setPannable(true);
        mainScroll.getStyleClass().add("category-scroll");
        // Removed mainScroll.setPickOnBounds(false); - VERY IMPORTANT FOR SCROLLING
        // Ensure background is visible behind ScrollPane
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

    private void handleAbandon() {
        SoloCategorySelectionView back = new SoloCategorySelectionView(stage);
        stage.setScene(back.getScene());
    }

    private void handleValidation() {
        validateBtn.setDisable(true);
        validateBtn.setText("VALIDATION EN COURS...");

        Map<String, String> wordsToValidate = new HashMap<>();
        Map<String, Category> categoryMap = new HashMap<>();

        for (Map.Entry<Category, TextField> entry : inputFields.entrySet()) {
            Category cat = entry.getKey();
            TextField field = entry.getValue();
            String word = field.getText().trim();

            field.getStyleClass().removeAll("game-input-valid", "game-input-invalid", "game-input-loading");

            if (word.isEmpty() || !word.toUpperCase().startsWith(gameLetter.toUpperCase())) {
                field.getStyleClass().add("game-input-invalid");
            } else {
                field.getStyleClass().add("game-input-loading");
                wordsToValidate.put(cat.getName(), word);
                categoryMap.put(cat.getName(), cat);
            }
        }

        if (wordsToValidate.isEmpty()) {
            validateBtn.setDisable(false);
            validateBtn.setText("VALIDER MES RÉPONSES");
            showFinalResults();
            return;
        }

        // Initialiser la validation par lots
        validationService.validateBatch(wordsToValidate, gameLetter)
                .thenAccept(results -> {
                    Platform.runLater(() -> {
                        for (Map.Entry<String, Boolean> res : results.entrySet()) {
                            Category cat = categoryMap.get(res.getKey());
                            TextField field = inputFields.get(cat);
                            if (field != null) {
                                field.getStyleClass().remove("game-input-loading");
                                if (res.getValue()) {
                                    field.getStyleClass().add("game-input-valid");
                                    // PERSISTENCE: Save the valid word to the database
                                    Word wordObj = new Word(wordsToValidate.get(res.getKey()), cat.getName());
                                    wordObj.setValidated(true);
                                    wordDAO.saveWord(wordObj);
                                } else {
                                    field.getStyleClass().add("game-input-invalid");
                                }
                            }
                        }

                        validateBtn.setDisable(false);
                        validateBtn.setText("VALIDER MES RÉPONSES");
                        showFinalResults();
                    });
                }).exceptionally(ex -> {
                    Platform.runLater(() -> {
                        System.err.println("Error during batch validation: " + ex.getMessage());
                        validateBtn.setDisable(false);
                        validateBtn.setText("VALIDER MES RÉPONSES");
                    });
                    return null;
                });
    }

    private void showFinalResults() {
        // Collect detailed data (Category Name -> [Word, Status (Boolean)])
        Map<String, Object[]> detailedResults = new HashMap<>();
        long validCount = 0;

        for (Map.Entry<Category, TextField> entry : inputFields.entrySet()) {
            String catName = entry.getKey().getName();
            String word = entry.getValue().getText().trim();
            boolean isValid = entry.getValue().getStyleClass().contains("game-input-valid");

            detailedResults.put(catName, new Object[] { word, isValid });
            if (isValid)
                validCount++;
        }

        int totalCategories = selectedCategories.size();
        final long finalValidCount = validCount;

        // Disable interaction during delay
        root.setMouseTransparent(true);

        // Show status in validateBtn
        validateBtn.setText("TRANSITION DANS 5S...");

        // 5 second delay before showing results
        PauseTransition delay = new PauseTransition(Duration.seconds(5));
        delay.setOnFinished(e -> {
            root.setMouseTransparent(false);
            SoloResultsView resultsView = new SoloResultsView(stage, finalValidCount, totalCategories,
                    selectedCategories, detailedResults);
            stage.setScene(resultsView.getScene());
            stage.setMaximized(true);
        });
        delay.play();
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "G", "S" }; // Added 'S'
        double[][] positions = {
                { 50, 200 }, // Top Left
                { 800, 50 } // Top Middle (for S)
        };

        for (int i = 0; i < letters.length; i++) {
            Text letterNode = new Text(letters[i]);
            letterNode.setFont(Font.font("Arial Black", 150));
            letterNode.getStyleClass().add("floating-letter");
            letterNode.setX(positions[i][0]);
            letterNode.setY(positions[i][1]);
            backgroundPane.getChildren().add(letterNode);
        }

        for (int i = 0; i < 14; i++) { // Increased to 14 boules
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
        btn.setMinWidth(250); // Slightly wider for game actions

        return btn;
    }
}
