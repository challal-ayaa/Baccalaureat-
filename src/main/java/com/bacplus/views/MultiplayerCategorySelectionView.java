package com.bacplus.views;

import com.bacplus.controllers.CategoryDAO;
import com.bacplus.models.Category;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MultiplayerCategorySelectionView {

    private StackPane root;
    private Scene scene;
    private Stage stage;
    private CategoryDAO categoryDAO;
    private GridPane categoryContainer;
    private List<CheckBox> checkBoxes = new ArrayList<>();
    private ToggleGroup diffGroup;
    private MultiplayerController multiplayerController;

    public MultiplayerCategorySelectionView(Stage stage) {
        this.stage = stage;
        this.categoryDAO = new CategoryDAO();
        this.multiplayerController = new MultiplayerController();
        initializeComponents();
        loadCategories();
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
        VBox mainContainer = new VBox(10);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(50));
        mainContainer.setMaxWidth(800);

        Text title = new Text("CHOISIR VOS CATÉGORIES");
        title.getStyleClass().add("subtitle-text");
        title.setFont(Font.font("Arial Black", 20));

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("category-scroll");
        scrollPane.setPrefHeight(280);

        categoryContainer = new GridPane();
        categoryContainer.setHgap(40);
        categoryContainer.setVgap(15);
        categoryContainer.setPadding(new Insets(20));
        categoryContainer.getStyleClass().add("content-container");

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        categoryContainer.getColumnConstraints().addAll(col1, col2);

        scrollPane.setContent(categoryContainer);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button startBtn = createStyledButton("CRÉER LA SALLE", "success", "🚀");
        startBtn.setOnAction(e -> handleCreateRoom());

        Button backBtn = createStyledButton("RETOUR", "info", "⬅");
        backBtn.setOnAction(e -> goBack());

        buttonBox.getChildren().addAll(backBtn, startBtn);
        VBox.setMargin(buttonBox, new Insets(40, 0, 0, 0));

        // Difficulty Selection Section
        VBox difficultyBox = new VBox(8);
        difficultyBox.setAlignment(Pos.CENTER);

        Text diffTitle = new Text("CHOISIR LE NIVEAU DE DIFFICULTÉ");
        diffTitle.getStyleClass().add("subtitle-text");
        diffTitle.setFont(Font.font("Arial Black", 20));
        diffTitle.setFill(javafx.scene.paint.Color.WHITE);

        HBox diffOptions = new HBox(15);
        diffOptions.setAlignment(Pos.CENTER);

        diffGroup = new ToggleGroup();
        String[] levels = { "Facile", "Moyen", "Difficile", "Très difficile" };

        for (String level : levels) {
            ToggleButton tb = new ToggleButton(level);
            tb.setToggleGroup(diffGroup);
            tb.getStyleClass().add("difficulty-btn");
            tb.setPrefWidth(150);
            diffOptions.getChildren().add(tb);
        }

        difficultyBox.getChildren().addAll(diffTitle, diffOptions);

        mainContainer.getChildren().addAll(title, scrollPane, difficultyBox, buttonBox);
        root.getChildren().add(mainContainer);
        StackPane.setAlignment(mainContainer, Pos.TOP_CENTER);
        mainContainer.setPadding(new Insets(80, 50, 50, 50));

        scene = new Scene(root);
    }

    private String getSelectedDifficulty(ToggleGroup group) {
        ToggleButton selected = (ToggleButton) group.getSelectedToggle();
        return selected != null ? selected.getText() : null;
    }

    private void loadCategories() {
        List<Category> categories = categoryDAO.getAllCategories();
        categoryContainer.getChildren().clear();
        checkBoxes.clear();

        if (categories == null || categories.isEmpty()) {
            Text emptyText = new Text("Aucune catégorie disponible. Veuillez en ajouter dans la gestion.");
            emptyText.getStyleClass().add("subtitle-text");
            categoryContainer.getChildren().add(emptyText);
        } else {
            int row = 0;
            int col = 0;
            for (Category cat : categories) {
                CheckBox cb = new CheckBox(cat.getName());
                cb.setUserData(cat);
                cb.getStyleClass().add("selection-item");
                cb.setPadding(new Insets(0, 20, 0, 0));

                // Limitation à 8 catégories
                cb.setOnAction(e -> {
                    long selectedCount = checkBoxes.stream().filter(CheckBox::isSelected).count();
                    if (selectedCount > 8) {
                        cb.setSelected(false);
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Limite atteinte");
                        alert.setHeaderText(null);
                        alert.setContentText("Vous ne pouvez pas sélectionner plus de 8 catégories.");
                        alert.showAndWait();
                    }
                });

                checkBoxes.add(cb);
                categoryContainer.add(cb, col, row);

                col++;
                if (col > 1) {
                    col = 0;
                    row++;
                }
            }
        }
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "K", "O", "E" };
        double[][] positions = {
                { 50, 200 },
                { 1100, 200 },
                { 100, 700 },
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

    private void handleCreateRoom() {
        List<Category> selected = new ArrayList<>();
        for (CheckBox cb : checkBoxes) {
            if (cb.isSelected()) {
                selected.add((Category) cb.getUserData());
            }
        }

        if (selected.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Attention");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner au moins une catégorie pour commencer.");
            alert.showAndWait();
        } else if (selected.size() > 8) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Attention");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner au maximum 8 catégories.");
            alert.showAndWait();
        } else {
            String difficulty = getSelectedDifficulty(diffGroup);
            if (difficulty == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Attention");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez sélectionner un niveau de difficulté.");
                alert.showAndWait();
                return;
            }

            try {
                // Create game room
                GameSession session = multiplayerController.createGameRoom(selected, difficulty);

                // Store in game state
                MultiplayerGameState gameState = MultiplayerGameState.getInstance();
                gameState.setCurrentSession(session);
                gameState.setPlayerNumber(1); // Creator is player 1
                gameState.setSelectedCategories(selected);
                gameState.setDifficulty(difficulty);

                // Navigate to lobby
                MultiplayerLobbyView lobbyView = new MultiplayerLobbyView(stage);
                stage.setScene(lobbyView.getScene());
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText("Erreur lors de la création de la salle");
                alert.setContentText("Détails: " + ex.getMessage());
                alert.showAndWait();
            }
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
