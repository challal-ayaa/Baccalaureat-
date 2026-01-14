package com.bacplus.views;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class ScoreDisplayView {
    private VBox root;
    private Scene scene;
    
    public ScoreDisplayView() {
        initializeComponents();
    }
    
    private void initializeComponents() {
        root = new VBox(15);
        root.setPadding(new Insets(30, 30, 30, 30));
        
        Label titleLabel = new Label("Scores des joueurs");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        TableView<PlayerScore> scoreTable = new TableView<>();
        
        TableColumn<PlayerScore, String> playerNameCol = new TableColumn<>("Joueur");
        playerNameCol.setCellValueFactory(new PropertyValueFactory<>("playerName"));
        
        TableColumn<PlayerScore, Integer> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("score"));
        
        scoreTable.getColumns().addAll(playerNameCol, scoreCol);
        
        // In a real implementation, this would be populated with actual scores
        // scoreTable.getItems().addAll(/* actual player scores */);
        
        Label gameResultLabel = new Label("Résultats de la partie:");
        gameResultLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label winnerLabel = new Label("Gagnant: "); // Would be populated with actual winner
        
        scoreTable.setPrefHeight(200); // Set a preferred height for the table
        
        // Add components to layout
        root.getChildren().addAll(
            titleLabel,
            scoreTable,
            gameResultLabel,
            winnerLabel
        );
        
        scene = new Scene(root, 500, 400);
    }
    
    public Scene getScene() {
        return scene;
    }
    
    public VBox getRoot() {
        return root;
    }
    
    // Inner class to represent player scores for the table
    public static class PlayerScore {
        private String playerName;
        private int score;
        
        public PlayerScore(String playerName, int score) {
            this.playerName = playerName;
            this.score = score;
        }
        
        public String getPlayerName() {
            return playerName;
        }
        
        public void setPlayerName(String playerName) {
            this.playerName = playerName;
        }
        
        public int getScore() {
            return score;
        }
        
        public void setScore(int score) {
            this.score = score;
        }
    }
}