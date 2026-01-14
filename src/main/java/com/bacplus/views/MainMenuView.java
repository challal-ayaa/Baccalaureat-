package com.bacplus.views;

import javafx.animation.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;
import com.bacplus.utils.ThemeManager;
import java.util.Random;

public class MainMenuView {
    private StackPane root;
    private Scene scene;
    private Stage stage;
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 800;

    public MainMenuView(Stage stage) {
        this.stage = stage;
        initializeComponents();
    }

    private void initializeComponents() {
        root = new StackPane();
        root.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        ThemeManager.applyTheme(root);

        // 1. Dynamic Background Elements
        Pane backgroundShapes = createBackgroundShapes();
        root.getChildren().add(backgroundShapes);

        // 2. Main Content
        VBox contentContainer = new VBox(80); // Added spacing to move cards lower
        contentContainer.setAlignment(Pos.CENTER);
        contentContainer.setPadding(new Insets(50, 50, 50, 50)); // Adjusted top padding for higher title

        // Title Section
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);

        Text title = new Text("BACCALAURÉAT+");
        title.setFont(Font.font("Arial Black", 80));
        title.getStyleClass().add("title-text");
        titleBox.getChildren().addAll(title);

        // Menu Items Container
        HBox menuContainer = new HBox();
        menuContainer.getStyleClass().add("menu-container");
        menuContainer.setAlignment(Pos.CENTER);

        // Create Menu Cards
        Pane soloCard = createMenuCard("SOLO", "Entraînez-vous seul", this::handleSoloGame);
        Pane multiCard = createMenuCard("MULTIJOUEUR", "Affrontez vos amis", this::handleMultiplayerGame);
        Pane categoriesCard = createMenuCard("CATÉGORIES", "Gérez vos thèmes", this::handleManageCategories);

        menuContainer.getChildren().addAll(soloCard, multiCard, categoriesCard);

        contentContainer.getChildren().addAll(titleBox, menuContainer);
        root.getChildren().add(contentContainer);

        // 3. Top HUD Bar
        HBox topBar = createTopBar(); // Create the top bar
        StackPane.setAlignment(topBar, Pos.TOP_CENTER); // Align it to the top
        root.getChildren().add(topBar);

        // 4. Entry Animations
        playEntryAnimations(titleBox, menuContainer);

        // Specific animation for Top Bar (Slide down)
        topBar.setTranslateY(-100);
        TranslateTransition ttTop = new TranslateTransition(Duration.millis(800), topBar);
        ttTop.setToY(0);
        ttTop.setDelay(Duration.millis(500));
        ttTop.play();

        scene = new Scene(root);
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER);
        topBar.setMaxHeight(80);
        topBar.setPrefWidth(WIDTH);

        // Spacer to push settings to the right
        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Theme Switcher Button
        HBox themeBtn = createIconButton("◑");
        themeBtn.setOnMouseClicked(e -> toggleTheme());

        topBar.getChildren().addAll(spacer, themeBtn);
        return topBar;
    }

    private void toggleTheme() {
        ThemeManager.toggleTheme(root);
    }

    private HBox createIconButton(String icon) {
        HBox btn = new HBox();
        btn.getStyleClass().add("icon-button");
        Text iconText = new Text(icon);
        iconText.getStyleClass().add("iconAvatar"); // Use class for color change
        btn.getChildren().add(iconText);
        return btn;
    }

    private Pane createMenuCard(String titleText, String subtitleText, Runnable action) {
        StackPane cardContainer = new StackPane();
        cardContainer.setPrefSize(280, 200); // Reduced height

        // Background styling pane
        StackPane cardBg = new StackPane();
        cardBg.getStyleClass().add("menu-card");

        // Content container
        VBox content = new VBox(10);
        content.setAlignment(Pos.CENTER);
        content.setMouseTransparent(true); // Don't capture mouse events on text

        Text title = new Text(titleText);
        title.setFont(Font.font("Arial", 28));
        title.getStyleClass().add("menu-card-title");

        Text subtitle = new Text(subtitleText);
        subtitle.setFont(Font.font("Segoe UI", 16));
        subtitle.setWrappingWidth(240);
        subtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        subtitle.getStyleClass().add("menu-card-desc");

        content.getChildren().addAll(title, subtitle);

        cardContainer.getChildren().addAll(cardBg, content);

        // Interactions
        cardContainer.setOnMouseClicked(e -> action.run());
        cardContainer.setCursor(javafx.scene.Cursor.HAND);

        // Animation only on background
        ScaleTransition st = new ScaleTransition(Duration.millis(200), cardBg);
        cardContainer.setOnMouseEntered(e -> {
            st.setToX(1.1);
            st.setToY(1.1);
            st.playFromStart();
        });
        cardContainer.setOnMouseExited(e -> {
            st.setToX(1.0);
            st.setToY(1.0);
            st.playFromStart();
        });

        return cardContainer;
    }

    private Pane createBackgroundShapes() {
        Pane pane = new Pane();
        Random rand = new Random();

        // 1. Existing Circles
        for (int i = 0; i < 5; i++) {
            double radius = 100 + rand.nextInt(200);
            Circle circle = new Circle(radius);
            circle.setCenterX(rand.nextInt(WIDTH));
            circle.setCenterY(rand.nextInt(HEIGHT));
            circle.getStyleClass().add("floating-shape");

            // Floating animation
            TranslateTransition tt = new TranslateTransition(Duration.seconds(10 + rand.nextInt(20)), circle);
            tt.setByX(rand.nextInt(100) - 50);
            tt.setByY(rand.nextInt(100) - 50);
            tt.setAutoReverse(true);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.play();

            pane.getChildren().add(circle);
        }

        // 2. Fixed Letters (A, O, E, I, K)
        // Letters matching title style and fixed in place
        String[] letters = { "A", "O", "E", "C" };
        double[][] positions = {
                { 50, 200 }, // Left Top
                { 1050, 200 }, // Right Top
                { 100, 650 }, // Left Bottom
                { 1000, 650 }, // Right Bottom
                { 500, 750 } // Center Bottom
        };

        for (int i = 0; i < letters.length && i < positions.length; i++) {
            Text letterNode = new Text(letters[i]);
            letterNode.setFont(Font.font("Arial Black", 150)); // Same font family as title
            letterNode.getStyleClass().add("floating-letter");

            // Fixed position
            letterNode.setX(positions[i][0]);
            letterNode.setY(positions[i][1]);

            // No Animation - Fixed Place

            pane.getChildren().add(letterNode);
        }

        return pane;
    }

    private void playEntryAnimations(VBox titleBox, HBox menuContainer) {
        // Title Fade In
        FadeTransition ftTitle = new FadeTransition(Duration.millis(1000), titleBox);
        ftTitle.setFromValue(0);
        ftTitle.setToValue(1);

        TranslateTransition ttTitle = new TranslateTransition(Duration.millis(1000), titleBox);
        ttTitle.setFromY(-50);
        ttTitle.setToY(0);

        ParallelTransition titleAnim = new ParallelTransition(ftTitle, ttTitle);
        titleAnim.play();

        // Cards Staggered Entry
        int delay = 200;
        for (javafx.scene.Node node : menuContainer.getChildren()) {
            node.setOpacity(0);
            node.setTranslateY(50);

            FadeTransition ft = new FadeTransition(Duration.millis(800), node);
            ft.setFromValue(0);
            ft.setToValue(1);

            TranslateTransition tt = new TranslateTransition(Duration.millis(800), node);
            tt.setFromY(50);
            tt.setToY(0);

            ParallelTransition cardAnim = new ParallelTransition(ft, tt);
            cardAnim.setDelay(Duration.millis(delay));
            cardAnim.play();

            delay += 150;
        }
    }

    // Handlers
    private void handleSoloGame() {
        try {
            SoloCategorySelectionView selectionView = new SoloCategorySelectionView(stage);
            stage.setScene(selectionView.getScene());
            stage.setMaximized(false);
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur lors du chargement du mode Solo");
            alert.setContentText("Détails: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void handleMultiplayerGame() {
        try {
            MultiplayerMenuView multiMenu = new MultiplayerMenuView(stage);
            stage.setScene(multiMenu.getScene());
            stage.setMaximized(false);
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur lors du chargement du mode Multijoueur");
            alert.setContentText("Détails: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void handleManageCategories() {
        try {
            // Navigate to Category Management View
            CategoryManagementView catView = new CategoryManagementView(stage);
            stage.setScene(catView.getScene());
            // Force re-maximize toggle
            stage.setMaximized(false);
            stage.setMaximized(true);
        } catch (Throwable e) {
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur de Connexion");
            alert.setHeaderText("Impossible d'accéder à la base de données");
            alert.setContentText("Erreur: " + e.getMessage()
                    + "\n\nVérifiez que la base de données 'BacPlusDB' existe et que le serveur SQL est accessible.");
            alert.showAndWait();
        }
    }

    public Scene getScene() {
        return scene;
    }

    public StackPane getRoot() {
        return root;
    }
}