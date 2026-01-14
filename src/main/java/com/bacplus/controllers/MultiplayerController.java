package com.bacplus.controllers;

import com.bacplus.models.Category;
import com.bacplus.models.GameSession;
import com.bacplus.services.ValidationService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Controller for multiplayer game functionality
 */
public class MultiplayerController {
    private GameSessionDAO gameSessionDAO;
    private ValidationService validationService;
    private Gson gson;
    private static final String ROOM_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int ROOM_CODE_LENGTH = 6;

    public MultiplayerController() {
        this.gameSessionDAO = new GameSessionDAO();
        this.validationService = new ValidationService();
        this.gson = new Gson();
    }

    /**
     * Generate a unique 6-character room code
     */
    public String generateRoomCode() {
        Random random = new Random();
        String code;
        int attempts = 0;
        int maxAttempts = 100;

        do {
            StringBuilder sb = new StringBuilder(ROOM_CODE_LENGTH);
            for (int i = 0; i < ROOM_CODE_LENGTH; i++) {
                int index = random.nextInt(ROOM_CODE_CHARS.length());
                sb.append(ROOM_CODE_CHARS.charAt(index));
            }
            code = sb.toString();
            attempts++;

            if (attempts >= maxAttempts) {
                throw new RuntimeException("Failed to generate unique room code after " + maxAttempts + " attempts");
            }
        } while (gameSessionDAO.getGameSessionByRoomCode(code) != null);

        return code;
    }

    /**
     * Create a new multiplayer game room
     */
    public GameSession createGameRoom(List<Category> categories, String difficulty) {
        GameSession session = new GameSession("multiplayer");
        session.setRoomCode(generateRoomCode());
        session.setStatus("WAITING");
        session.setDifficulty(difficulty);

        // Generate random letter based on difficulty
        session.setGameLetter(pickRandomLetter(difficulty));

        // Save selected category IDs as JSON
        com.google.gson.JsonArray categoryIds = new com.google.gson.JsonArray();
        for (Category cat : categories) {
            categoryIds.add(cat.getId());
        }
        session.setSelectedCategories(gson.toJson(categoryIds));

        // Initialize scores
        session.setPlayer1Score(0);
        session.setPlayer2Score(0);

        // Save to database
        gameSessionDAO.saveGameSession(session);

        return session;
    }

    /**
     * Join an existing game room
     */
    public GameSession joinGameRoom(String roomCode) {
        GameSession session = gameSessionDAO.getGameSessionByRoomCode(roomCode.toUpperCase());

        if (session == null) {
            return null; // Room not found
        }

        if (!"WAITING".equals(session.getStatus())) {
            return null; // Room already started or completed
        }

        return session;
    }

    /**
     * Get a game session by ID (for reloading latest data)
     */
    public GameSession getGameSessionById(Long id) {
        return gameSessionDAO.getGameSessionById(id);
    }

    /**
     * Start the game (called when player 2 joins)
     */
    public void startGame(GameSession session) {
        session.setStatus("IN_PROGRESS");
        session.setStartTime(LocalDateTime.now());
        gameSessionDAO.updateGameSession(session);
    }

    /**
     * Submit player answers
     */
    public void submitAnswers(GameSession session, Map<Category, String> answers, boolean isPlayer1) {
        // Convert answers to JSON format
        JsonObject jsonAnswers = new JsonObject();
        for (Map.Entry<Category, String> entry : answers.entrySet()) {
            jsonAnswers.addProperty(entry.getKey().getName(), entry.getValue());
        }

        String jsonString = gson.toJson(jsonAnswers);
        System.out.println("Submitting answers for " + (isPlayer1 ? "Player 1" : "Player 2") + ": " + jsonString);

        // CRITICAL: Reload session from database to get the latest data
        // This prevents one player from overwriting the other player's answers
        GameSession latestSession = gameSessionDAO.getGameSessionById(session.getId());

        if (latestSession == null) {
            System.err.println("ERROR: Could not reload session from database!");
            return;
        }

        // Update the appropriate player's answers on the LATEST session
        if (isPlayer1) {
            latestSession.setPlayer1Answers(jsonString);
        } else {
            latestSession.setPlayer2Answers(jsonString);
        }

        gameSessionDAO.updateGameSession(latestSession);
        System.out.println("Answers saved to database for " + (isPlayer1 ? "Player 1" : "Player 2"));
    }

    /**
     * Calculate scores for both players and store validation results
     */
    public CompletableFuture<Void> calculateScores(GameSession session, List<Category> categories) {
        return CompletableFuture.runAsync(() -> {
            try {
                JsonObject p1AnswersJson = session.getPlayer1Answers() != null
                        ? gson.fromJson(session.getPlayer1Answers(), JsonObject.class)
                        : new JsonObject();
                JsonObject p2AnswersJson = session.getPlayer2Answers() != null
                        ? gson.fromJson(session.getPlayer2Answers(), JsonObject.class)
                        : new JsonObject();

                Map<String, String> p1Batch = new HashMap<>();
                Map<String, String> p2Batch = new HashMap<>();

                for (Category category : categories) {
                    String catName = category.getName();
                    String p1Ans = p1AnswersJson.has(catName) ? p1AnswersJson.get(catName).getAsString().trim() : "";
                    String p2Ans = p2AnswersJson.has(catName) ? p2AnswersJson.get(catName).getAsString().trim() : "";

                    if (!p1Ans.isEmpty()) {
                        p1Batch.put(catName, p1Ans);
                    }
                    if (!p2Ans.isEmpty()) {
                        p2Batch.put(catName, p2Ans);
                    }
                }

                // Combine P1 and P2 answers into a single batch to save API quota
                // Use a unique ID as key to avoid category name corruption in DB
                Map<String, String> combinedBatch = new HashMap<>();
                Map<String, String> p1KeyMap = new HashMap<>(); // ID -> CategoryName
                Map<String, String> p2KeyMap = new HashMap<>();

                int idCounter = 1;
                for (Map.Entry<String, String> entry : p1Batch.entrySet()) {
                    String id = "P1_" + (idCounter++);
                    combinedBatch.put(id, entry.getValue());
                    p1KeyMap.put(id, entry.getKey());
                }
                for (Map.Entry<String, String> entry : p2Batch.entrySet()) {
                    String id = "P2_" + (idCounter++);
                    combinedBatch.put(id, entry.getValue());
                    p2KeyMap.put(id, entry.getKey());
                }

                // Call ValidationService with the combined batch (passing "N/A" as letter is
                // handled by validateBatch)
                Map<String, Boolean> combinedResults = validationService.validateBatch(combinedBatch,
                        session.getGameLetter()).get();

                // Split results back for P1 and P2 using the maps
                Map<String, Boolean> p1Results = new HashMap<>();
                Map<String, Boolean> p2Results = new HashMap<>();
                for (Map.Entry<String, Boolean> entry : combinedResults.entrySet()) {
                    String key = entry.getKey();
                    if (p1KeyMap.containsKey(key)) {
                        p1Results.put(p1KeyMap.get(key), entry.getValue());
                    } else if (p2KeyMap.containsKey(key)) {
                        p2Results.put(p2KeyMap.get(key), entry.getValue());
                    }
                }

                // Process results
                int p1Score = 0;
                int p2Score = 0;
                JsonObject p1Validation = new JsonObject();
                JsonObject p2Validation = new JsonObject();

                for (Category category : categories) {
                    String catName = category.getName();
                    boolean p1Val = p1Results.getOrDefault(catName, false);
                    boolean p2Val = p2Results.getOrDefault(catName, false);

                    if (p1Val) {
                        p1Score += 10;
                    }
                    if (p2Val) {
                        p2Score += 10;
                    }

                    p1Validation.addProperty(catName, p1Val);
                    p2Validation.addProperty(catName, p2Val);
                }

                session.setPlayer1Score(p1Score);
                session.setPlayer2Score(p2Score);
                session.setPlayer1Validation(gson.toJson(p1Validation));
                session.setPlayer2Validation(gson.toJson(p2Validation));
                session.setStatus("COMPLETED");
                session.setEndTime(LocalDateTime.now());

                if (p1Score > p2Score) {
                    session.setWinnerId(1L);
                } else if (p2Score > p1Score) {
                    session.setWinnerId(2L);
                } else {
                    session.setWinnerId(0L);
                }

                gameSessionDAO.updateGameSession(session);
                System.out.println("Scores calculated - Player 1: " + p1Score + ", Player 2: " + p2Score);

            } catch (Exception e) {
                System.err.println("Error in calculateScores: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * Get categories from a game session
     */
    public List<Category> getCategoriesFromSession(GameSession session) {
        List<Category> categories = new ArrayList<>();

        if (session.getSelectedCategories() == null || session.getSelectedCategories().isEmpty()) {
            return categories;
        }

        try {
            com.google.gson.JsonArray categoryIds = gson.fromJson(session.getSelectedCategories(),
                    com.google.gson.JsonArray.class);
            com.bacplus.controllers.CategoryDAO categoryDAO = new com.bacplus.controllers.CategoryDAO();

            for (com.google.gson.JsonElement idElement : categoryIds) {
                Long categoryId = idElement.getAsLong();
                Category cat = categoryDAO.getCategoryById(categoryId);
                if (cat != null) {
                    categories.add(cat);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading categories from session: " + e.getMessage());
            e.printStackTrace();
        }

        return categories;
    }

    /**
     * Pick a random letter based on difficulty
     */
    private String pickRandomLetter(String difficulty) {
        String letters;
        switch (difficulty) {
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
                break;
        }
        Random rand = new Random();
        return String.valueOf(letters.charAt(rand.nextInt(letters.length())));
    }
}