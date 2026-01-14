package com.bacplus.controllers;

import com.bacplus.models.GameSession;
import com.bacplus.models.Player;

public class MultiplayerManager {
    private PlayerDAO playerDAO;
    private GameSessionDAO gameSessionDAO;

    public MultiplayerManager() {
        this.playerDAO = new PlayerDAO();
        this.gameSessionDAO = new GameSessionDAO();
    }

    public boolean registerPlayer(String username, String password) {
        // In a real implementation, this would hash the password and store the player
        Player existingPlayer = playerDAO.getPlayerByUsername(username);
        if (existingPlayer == null) {
            Player newPlayer = new Player(username);
            playerDAO.savePlayer(newPlayer);
            System.out.println("Player registered: " + username);
            return true;
        } else {
            System.out.println("Username already exists: " + username);
            return false;
        }
    }

    public Player loginPlayer(String username, String password) {
        // In a real implementation, this would verify the hashed password
        Player player = playerDAO.getPlayerByUsername(username);
        if (player != null) {
            System.out.println("Player logged in: " + username);
            return player;
        } else {
            System.out.println("Invalid credentials for: " + username);
            return null;
        }
    }

    public GameSession createGameSession(Player[] players) {
        if (players.length < 2) {
            System.out.println("Need at least 2 players to start a multiplayer game");
            return null;
        }

        GameSession session = new GameSession("multiplayer");
        session.setPlayers(java.util.Arrays.asList(players));
        gameSessionDAO.saveGameSession(session);

        System.out.println("Created multiplayer session with " + players.length + " players");
        return session;
    }

    public boolean joinGameSession(String sessionId, Player player) {
        // In a real implementation, this would connect to a remote game session
        System.out.println(player.getUsername() + " attempting to join session: " + sessionId);
        return true; // Simplified for demo purposes
    }
}