package com.bacplus.views;

import com.bacplus.controllers.CategoryDAO;
import com.bacplus.models.Category;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import java.util.Random;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;

import com.bacplus.utils.ThemeManager;
import java.util.Optional;

public class CategoryManagementView {

    private StackPane root;
    private Scene scene;
    private TableView<Category> table;
    private ObservableList<Category> categoryList;
    private CategoryDAO categoryDAO;
    private Stage stage; // Reference to the primary stage to switch back to MainMenu

    public CategoryManagementView(Stage stage) {
        this.stage = stage;
        this.categoryDAO = new CategoryDAO();
        initializeComponents();
        loadData();
        stage.setMaximized(true); // Ensure full screen when entering this view
    }

    private void initializeComponents() {
        System.out.println("DEBUG: Initializing CategoryManagementView Modern UI...");
        root = new StackPane();
        root.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        ThemeManager.applyTheme(root);
        // Stylesheet will be added to Scene later to ensure coverage

        // Background Animations (explicitly aligned to TOP_LEFT)
        Pane backgroundPane = new Pane();
        backgroundPane.setPickOnBounds(false); // Let clicks pass through to UI

        // Ensure the background pane covers the whole screen for absolute positioning
        javafx.geometry.Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        backgroundPane.setPrefSize(screenBounds.getWidth(), screenBounds.getHeight());

        addFloatingBackground(backgroundPane);
        root.getChildren().add(backgroundPane);
        StackPane.setAlignment(backgroundPane, Pos.TOP_LEFT);

        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(30));
        // Increased width as requested
        mainContainer.setMaxWidth(1000);

        // Header
        Text title = new Text("GESTION DES CATÉGORIES");
        title.getStyleClass().add("title-text");
        title.setFont(Font.font("Arial Black", 40));

        // Table
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("custom-table");
        // Adjusted table height to fit new window size
        table.setPrefHeight(380);

        TableColumn<Category, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Category, String> nameCol = new TableColumn<>("Nom de la Catégorie");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        table.getColumns().addAll(idCol, nameCol);

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnAdd = createStyledButton("Ajouter une catégorie", "success", "➕");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setOnAction(e -> showAddDialog());

        Button btnEdit = createStyledButton("Modifier une catégorie", "warning", "📝");
        btnEdit.setMaxWidth(Double.MAX_VALUE);
        btnEdit.setOnAction(e -> showEditDialog());

        Button btnDelete = createStyledButton("Supprimer une catégorie", "danger", "🗑");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        btnDelete.setOnAction(e -> deleteSelected());

        Button btnBack = createStyledButton("Retour au menu principal", "info", "⬅");
        btnBack.setOnAction(e -> goBack());

        buttonBox.getChildren().addAll(btnAdd, btnEdit, btnDelete, btnBack);

        // Add mainContainer directly to root (No Glass Card)
        mainContainer.getChildren().addAll(title, table, buttonBox);
        root.getChildren().add(mainContainer);

        // Remove fixed dimensions to allow stage maximization to work correctly
        scene = new Scene(root);
        try {
            String cssUrl = getClass().getResource("/style.css").toExternalForm();
            scene.getStylesheets().add(cssUrl);
            System.out.println("DEBUG: CSS loaded from " + cssUrl);
        } catch (Exception e) {
            System.err.println("ERROR: Could not load style.css! " + e.getMessage());
            e.printStackTrace();
        }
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

        return btn;
    }

    private void loadData() {
        categoryList = FXCollections.observableArrayList(categoryDAO.getAllCategories());
        table.setItems(categoryList);
    }

    private void showAddDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ajouter une catégorie");
        dialog.setHeaderText("Nouvelle Catégorie");
        dialog.setContentText("Nom:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                Category newCat = new Category(name);
                categoryDAO.saveCategory(newCat);
                loadData();
            }
        });
    }

    private void showEditDialog() {
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection requise", "Veuillez sélectionner une catégorie à modifier.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Modifier une catégorie");
        dialog.setHeaderText("Modifier la Catégorie #" + selected.getId());
        dialog.setContentText("Nom:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                selected.setName(name);
                categoryDAO.updateCategory(selected);
                loadData();
                table.refresh();
            }
        });
    }

    private void deleteSelected() {
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection requise", "Veuillez sélectionner une catégorie à supprimer.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la catégorie ?");
        alert.setContentText("Cela supprimera également tous les mots associés.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            categoryDAO.deleteCategory(selected.getId());
            loadData();
        }
    }

    private void goBack() {
        MainMenuView mainMenu = new MainMenuView(stage);
        stage.setScene(mainMenu.getScene());
        // Force Windows to re-maximize by toggling
        stage.setMaximized(false);
        stage.setMaximized(true);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Scene getScene() {
        return scene;
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();

        // 1. Fixed Letters (A, C, H)
        String[] letters = { "A", "H" };
        double[][] positions = {
                { 50, 200 }, // A - Top Left
                { 1000, 650 }, // H - Bottom Right
        };

        for (int i = 0; i < letters.length; i++) {
            Text letterNode = new Text(letters[i]);
            letterNode.setFont(Font.font("Arial Black", 150));
            letterNode.getStyleClass().add("floating-letter");

            // Explicitly set coordinates in the Pane
            letterNode.setX(positions[i][0]);
            letterNode.setY(positions[i][1]);

            backgroundPane.getChildren().add(letterNode);
        }

        // 2. Floating Circles ("Boules") - Reduced count to 12
        for (int i = 0; i < 12; i++) {
            Circle circle = new Circle(rand.nextInt(60) + 20);
            circle.getStyleClass().add("floating-shape");

            // Position in the Pane
            circle.setLayoutX(rand.nextInt(1920));
            circle.setLayoutY(rand.nextInt(1080));

            backgroundPane.getChildren().add(circle);

            // Movement
            TranslateTransition tt = new TranslateTransition(Duration.seconds(rand.nextInt(20) + 15), circle);
            tt.setByX(rand.nextInt(200) - 100);
            tt.setByY(rand.nextInt(200) - 100);
            tt.setAutoReverse(true);
            tt.setCycleCount(TranslateTransition.INDEFINITE);
            tt.play();
        }
    }
}