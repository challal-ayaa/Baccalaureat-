package com.bacplus.models;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

@Entity
@Table(name = "game_sessions")
public class GameSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_date")
    private LocalDateTime sessionDate;

    @Column(name = "game_mode") // "solo" or "multiplayer"
    private String gameMode;

    @ManyToMany
    @JoinTable(name = "game_session_players", joinColumns = @JoinColumn(name = "session_id"), inverseJoinColumns = @JoinColumn(name = "player_id"))
    private List<Player> players;

    @Column(name = "winner_id")
    private Long winnerId;

    @Column(name = "room_code", unique = true, length = 6)
    private String roomCode;

    @Column(name = "game_letter", length = 1)
    private String gameLetter;

    @Column(name = "status") // "WAITING", "IN_PROGRESS", "COMPLETED"
    private String status;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "player1_answers", columnDefinition = "TEXT")
    private String player1Answers; // JSON format

    @Column(name = "player2_answers", columnDefinition = "TEXT")
    private String player2Answers; // JSON format

    @Column(name = "player1_score")
    private Integer player1Score;

    @Column(name = "player2_score")
    private Integer player2Score;

    @Column(name = "difficulty")
    private String difficulty;

    @Column(name = "player1_validation", columnDefinition = "TEXT")
    private String player1Validation; // JSON format - stores Wikipedia validation results

    @Column(name = "player2_validation", columnDefinition = "TEXT")
    private String player2Validation; // JSON format - stores Wikipedia validation results

    @Column(name = "selected_categories", columnDefinition = "TEXT")
    private String selectedCategories; // JSON format - stores selected category IDs

    // Constructors
    public GameSession() {
        this.sessionDate = LocalDateTime.now();
    }

    public GameSession(String gameMode) {
        this.gameMode = gameMode;
        this.sessionDate = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDateTime sessionDate) {
        this.sessionDate = sessionDate;
    }

    public String getGameMode() {
        return gameMode;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public Long getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Long winnerId) {
        this.winnerId = winnerId;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getGameLetter() {
        return gameLetter;
    }

    public void setGameLetter(String gameLetter) {
        this.gameLetter = gameLetter;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getPlayer1Answers() {
        return player1Answers;
    }

    public void setPlayer1Answers(String player1Answers) {
        this.player1Answers = player1Answers;
    }

    public String getPlayer2Answers() {
        return player2Answers;
    }

    public void setPlayer2Answers(String player2Answers) {
        this.player2Answers = player2Answers;
    }

    public Integer getPlayer1Score() {
        return player1Score;
    }

    public void setPlayer1Score(Integer player1Score) {
        this.player1Score = player1Score;
    }

    public Integer getPlayer2Score() {
        return player2Score;
    }

    public void setPlayer2Score(Integer player2Score) {
        this.player2Score = player2Score;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getPlayer1Validation() {
        return player1Validation;
    }

    public void setPlayer1Validation(String player1Validation) {
        this.player1Validation = player1Validation;
    }

    public String getPlayer2Validation() {
        return player2Validation;
    }

    public void setPlayer2Validation(String player2Validation) {
        this.player2Validation = player2Validation;
    }

    public String getSelectedCategories() {
        return selectedCategories;
    }

    public void setSelectedCategories(String selectedCategories) {
        this.selectedCategories = selectedCategories;
    }
}