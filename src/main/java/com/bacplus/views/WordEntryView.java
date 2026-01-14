package com.bacplus.views;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class WordEntryView {
    private VBox root;
    private Scene scene;
    
    public WordEntryView() {
        initializeComponents();
    }
    
    private void initializeComponents() {
        root = new VBox(15);
        root.setPadding(new Insets(30, 30, 30, 30));
        
        // Create UI elements for word entry
        Label titleLabel = new Label("Saisie des mots");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        ComboBox<String> categoryComboBox = new ComboBox<>();
        categoryComboBox.setPromptText("Sélectionnez une catégorie");
        // In a real implementation, this would be populated with actual categories
        
        TextField wordField = new TextField();
        wordField.setPromptText("Entrez un mot");
        
        Button validateButton = new Button("Valider le mot");
        validateButton.setOnAction(e -> handleValidateWord(wordField.getText(), categoryComboBox.getValue()));
        
        Button addButton = new Button("Ajouter à la catégorie");
        addButton.setOnAction(e -> handleAddWord(wordField.getText(), categoryComboBox.getValue()));
        
        Button backButton = new Button("Retour");
        backButton.setOnAction(e -> handleBack());
        
        // Add components to layout
        root.getChildren().addAll(
            titleLabel,
            categoryComboBox,
            wordField,
            validateButton,
            addButton,
            backButton
        );
        
        scene = new Scene(root, 400, 400);
    }
    
    private void handleValidateWord(String word, String category) {
        System.out.println("Validating word: " + word + " in category: " + category);
        // In a real implementation, this would validate the word format/length/rules
    }
    
    private void handleAddWord(String word, String category) {
        System.out.println("Adding word: " + word + " to category: " + category);
        // In a real implementation, this would add the word to the database
    }
    
    private void handleBack() {
        System.out.println("Returning to previous screen...");
        // In a real implementation, this would return to the previous screen
    }
    
    public Scene getScene() {
        return scene;
    }
    
    public VBox getRoot() {
        return root;
    }
}