package com.bacplus.utils;

import com.bacplus.models.Category;
import com.bacplus.models.GameSession;
import java.util.List;

/**
 * Singleton class to manage the current multiplayer game state
 */
public class MultiplayerGameState {
    private static MultiplayerGameState instance;

    private GameSession currentSession;
    private int playerNumber; // 1 or 2
    private List<Category> selectedCategories;
    private String difficulty;

    private MultiplayerGameState() {
        // Private constructor for singleton
    }

    public static MultiplayerGameState getInstance() {
        if (instance == null) {
            instance = new MultiplayerGameState();
        }
        return instance;
    }

    public void reset() {
        currentSession = null;
        playerNumber = 0;
        selectedCategories = null;
        difficulty = null;
    }

    // Getters and setters
    public GameSession getCurrentSession() {
        return currentSession;
    }

    public void setCurrentSession(GameSession currentSession) {
        this.currentSession = currentSession;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }

    public void setPlayerNumber(int playerNumber) {
        this.playerNumber = playerNumber;
    }

    public List<Category> getSelectedCategories() {
        return selectedCategories;
    }

    public void setSelectedCategories(List<Category> selectedCategories) {
        this.selectedCategories = selectedCategories;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public boolean isPlayer1() {
        return playerNumber == 1;
    }

    public boolean isPlayer2() {
        return playerNumber == 2;
    }
}
