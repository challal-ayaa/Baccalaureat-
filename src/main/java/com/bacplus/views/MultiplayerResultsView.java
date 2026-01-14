package com.bacplus.views;

import com.bacplus.controllers.GameSessionDAO;
import com.bacplus.models.Category;
import com.bacplus.models.GameSession;
import com.bacplus.utils.MultiplayerGameState;
import com.bacplus.utils.ThemeManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import java.io.FileOutputStream;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.Random;

public class MultiplayerResultsView {

    private StackPane root;
    private Scene scene;
    private Stage stage;
    private MultiplayerGameState gameState;
    private GameSession session;
    private Gson gson;

    public MultiplayerResultsView(Stage stage) {
        this.stage = stage;
        this.gameState = MultiplayerGameState.getInstance();
        this.gson = new Gson();

        // Reload session to get latest scores
        GameSessionDAO sessionDAO = new GameSessionDAO();
        this.session = sessionDAO.getGameSessionById(gameState.getCurrentSession().getId());

        initializeComponents();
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

        VBox mainLayout = new VBox(30);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(60, 50, 60, 50));

        // Winner Announcement
        Text winnerText = createWinnerAnnouncement();
        winnerText.getStyleClass().add("title-text");
        winnerText.setFont(Font.font("Arial Black", 40));

        // Scores Display
        HBox scoresBox = new HBox(50);
        scoresBox.setAlignment(Pos.CENTER);

        VBox player1Box = createPlayerScoreBox(1, session.getPlayer1Score());
        VBox player2Box = createPlayerScoreBox(2, session.getPlayer2Score());

        scoresBox.getChildren().addAll(player1Box, player2Box);

        // Detailed Results - REMOVED per user request
        // VBox detailsBox = createDetailsBox();

        // Buttons
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button replayBtn = createStyledButton("REJOUER", "success", "🔄");
        replayBtn.setOnAction(e -> handleReplay());

        Button menuBtn = createStyledButton("MENU PRINCIPAL", "info", "🏠");
        menuBtn.setOnAction(e -> handleMainMenu());

        Button pdfBtn = createStyledButton("EXPORTER PDF", "primary", "📄");
        pdfBtn.setOnAction(e -> handleExportPDF());

        buttonBox.getChildren().addAll(menuBtn, pdfBtn, replayBtn);

        mainLayout.getChildren().addAll(winnerText, scoresBox, buttonBox);

        ScrollPane mainScroll = new ScrollPane(mainLayout);
        mainScroll.setFitToWidth(true);
        mainScroll.setFitToHeight(true);
        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScroll.setPannable(true);
        mainScroll.getStyleClass().add("category-scroll");
        mainScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        root.getChildren().add(mainScroll);

        scene = new Scene(root);
    }

    private Text createWinnerAnnouncement() {
        int p1Score = session.getPlayer1Score() != null ? session.getPlayer1Score() : 0;
        int p2Score = session.getPlayer2Score() != null ? session.getPlayer2Score() : 0;

        Text text;
        if (p1Score > p2Score) {
            text = new Text("🏆 JOUEUR 1 GAGNE ! 🏆");
            text.setFill(Color.web("#f1c40f"));
        } else if (p2Score > p1Score) {
            text = new Text("🏆 JOUEUR 2 GAGNE ! 🏆");
            text.setFill(Color.web("#f1c40f"));
        } else {
            text = new Text("🤝 ÉGALITÉ ! 🤝");
            text.setFill(Color.web("#3498db"));
        }

        return text;
    }

    private VBox createPlayerScoreBox(int playerNum, Integer score) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("content-container");
        box.setPadding(new Insets(30));
        box.setMinWidth(250);

        // Ranking
        int p1Score = session.getPlayer1Score() != null ? session.getPlayer1Score() : 0;
        int p2Score = session.getPlayer2Score() != null ? session.getPlayer2Score() : 0;

        String ranking;
        Color rankColor;
        if (p1Score == p2Score) {
            ranking = "🥈 2ème";
            rankColor = Color.web("#95a5a6");
        } else if ((playerNum == 1 && p1Score > p2Score) || (playerNum == 2 && p2Score > p1Score)) {
            ranking = "🥇 1er";
            rankColor = Color.web("#f1c40f");
        } else {
            ranking = "🥈 2ème";
            rankColor = Color.web("#95a5a6");
        }

        Text rankText = new Text(ranking);
        rankText.setFont(Font.font("Arial Black", 24));
        rankText.setFill(rankColor);

        Text playerLabel = new Text("JOUEUR " + playerNum);
        playerLabel.setFont(Font.font("Arial Black", 20));
        playerLabel.setFill(Color.WHITE);

        Text scoreDisplay = new Text((score != null ? score : 0) + " pts");
        scoreDisplay.setFont(Font.font("Arial Black", 36));

        // Color logic: Green for win, Red for loss, Yellow for tie
        if (p1Score == p2Score) {
            scoreDisplay.setFill(Color.YELLOW);
        } else if ((playerNum == 1 && p1Score > p2Score) || (playerNum == 2 && p2Score > p1Score)) {
            scoreDisplay.setFill(Color.web("#2ecc71")); // Green
        } else {
            scoreDisplay.setFill(Color.web("#e74c3c")); // Red
        }

        box.getChildren().addAll(rankText, playerLabel, scoreDisplay);
        return box;
    }

    private VBox createDetailsBox() {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("content-container");
        box.setPadding(new Insets(30));
        box.setMaxWidth(900);

        Text title = new Text("DÉTAILS DES RÉPONSES");
        title.setFont(Font.font("Arial Black", 20));
        title.setFill(Color.WHITE);

        // Parse answers
        JsonObject p1Answers = session.getPlayer1Answers() != null
                ? gson.fromJson(session.getPlayer1Answers(), JsonObject.class)
                : new JsonObject();
        JsonObject p2Answers = session.getPlayer2Answers() != null
                ? gson.fromJson(session.getPlayer2Answers(), JsonObject.class)
                : new JsonObject();

        VBox answersBox = new VBox(10);
        answersBox.setAlignment(Pos.CENTER_LEFT);

        List<Category> categories = gameState.getSelectedCategories();
        if (categories != null) {
            for (Category category : categories) {
                String catName = category.getName();
                String p1Answer = p1Answers.has(catName) ? p1Answers.get(catName).getAsString() : "";
                String p2Answer = p2Answers.has(catName) ? p2Answers.get(catName).getAsString() : "";

                HBox answerRow = createAnswerRow(catName, p1Answer, p2Answer);
                answersBox.getChildren().add(answerRow);
            }
        }

        box.getChildren().addAll(title, answersBox);
        return box;
    }

    private HBox createAnswerRow(String category, String p1Answer, String p2Answer) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 5;");

        Text catText = new Text(category.toUpperCase());
        catText.setFont(Font.font("Arial Black", 12));
        catText.setFill(Color.web("#3498db"));
        catText.setWrappingWidth(150);

        // Get validation results from database
        JsonObject p1Validation = session.getPlayer1Validation() != null
                ? gson.fromJson(session.getPlayer1Validation(), JsonObject.class)
                : new JsonObject();
        JsonObject p2Validation = session.getPlayer2Validation() != null
                ? gson.fromJson(session.getPlayer2Validation(), JsonObject.class)
                : new JsonObject();

        // Player 1 answer with validation
        HBox p1Box = new HBox(5);
        p1Box.setAlignment(Pos.CENTER_LEFT);

        String p1Display = p1Answer.isEmpty() ? "---" : p1Answer;
        boolean p1Valid = p1Validation.has(category) && p1Validation.get(category).getAsBoolean();

        Text p1Icon = new Text(p1Answer.isEmpty() ? "⚪" : (p1Valid ? "✅" : "❌"));
        p1Icon.setFont(Font.font("Arial", 16));

        Text p1Text = new Text("J1: " + p1Display);
        p1Text.setFont(Font.font("Arial", 14));
        p1Text.setFill(p1Valid && !p1Answer.isEmpty() ? Color.web("#2ecc71") : Color.WHITE);
        p1Text.setWrappingWidth(280);

        p1Box.getChildren().addAll(p1Icon, p1Text);

        // Player 2 answer with validation
        HBox p2Box = new HBox(5);
        p2Box.setAlignment(Pos.CENTER_LEFT);

        String p2Display = p2Answer.isEmpty() ? "---" : p2Answer;
        boolean p2Valid = p2Validation.has(category) && p2Validation.get(category).getAsBoolean();

        Text p2Icon = new Text(p2Answer.isEmpty() ? "⚪" : (p2Valid ? "✅" : "❌"));
        p2Icon.setFont(Font.font("Arial", 16));

        Text p2Text = new Text("J2: " + p2Display);
        p2Text.setFont(Font.font("Arial", 14));
        p2Text.setFill(p2Valid && !p2Answer.isEmpty() ? Color.web("#2ecc71") : Color.WHITE);
        p2Text.setWrappingWidth(280);

        p2Box.getChildren().addAll(p2Icon, p2Text);

        row.getChildren().addAll(catText, p1Box, p2Box);
        return row;
    }

    private void addFloatingBackground(Pane backgroundPane) {
        Random rand = new Random();
        String[] letters = { "W", "R" };
        double[][] positions = {
                { 50, 200 },
                { 1100, 200 }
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

    private void handleReplay() {
        // Reset game state and go to multiplayer menu
        gameState.reset();
        MultiplayerMenuView multiMenu = new MultiplayerMenuView(stage);
        stage.setScene(multiMenu.getScene());
        stage.setMaximized(false);
        stage.setMaximized(true);
    }

    private void handleMainMenu() {
        // Reset game state and go to main menu
        gameState.reset();
        MainMenuView mainMenu = new MainMenuView(stage);
        stage.setScene(mainMenu.getScene());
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

    private void handleExportPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer les résultats");
        fileChooser.setInitialFileName("Resultats_Multiplayer_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                // Title
                com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24);
                Paragraph title = new Paragraph("RÉSULTATS DU BACCALAURÉAT+", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);
                document.add(new Paragraph(" "));

                // Game Info
                document.add(new Paragraph(
                        "Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
                document.add(new Paragraph("Lettre de la partie: " + session.getGameLetter()));
                document.add(new Paragraph(" "));

                // Winner
                int p1Score = session.getPlayer1Score() != null ? session.getPlayer1Score() : 0;
                int p2Score = session.getPlayer2Score() != null ? session.getPlayer2Score() : 0;
                String winnerMsg = p1Score > p2Score ? "Vainqueur: Joueur 1"
                        : (p2Score > p1Score ? "Vainqueur: Joueur 2" : "Égalité");
                document.add(new Paragraph(winnerMsg));
                document.add(new Paragraph(" "));

                // Scores
                document.add(new Paragraph("Joueur 1: " + p1Score + " pts"));
                document.add(new Paragraph("Joueur 2: " + p2Score + " pts"));
                document.add(new Paragraph(" "));

                // Details (Even if hidden in UI, useful in PDF)
                document.add(new Paragraph("DÉTAILS DES RÉPONSES:"));
                document.add(new Paragraph(" "));

                JsonObject p1Answers = session.getPlayer1Answers() != null
                        ? gson.fromJson(session.getPlayer1Answers(), JsonObject.class)
                        : new JsonObject();
                JsonObject p2Answers = session.getPlayer2Answers() != null
                        ? gson.fromJson(session.getPlayer2Answers(), JsonObject.class)
                        : new JsonObject();
                JsonObject p1Val = session.getPlayer1Validation() != null
                        ? gson.fromJson(session.getPlayer1Validation(), JsonObject.class)
                        : new JsonObject();
                JsonObject p2Val = session.getPlayer2Validation() != null
                        ? gson.fromJson(session.getPlayer2Validation(), JsonObject.class)
                        : new JsonObject();

                List<Category> categories = gameState.getSelectedCategories();
                if (categories != null) {
                    for (Category cat : categories) {
                        String catName = cat.getName();
                        String p1A = p1Answers.has(catName) ? p1Answers.get(catName).getAsString() : "---";
                        String p2A = p2Answers.has(catName) ? p2Answers.get(catName).getAsString() : "---";
                        boolean p1V = p1Val.has(catName) && p1Val.get(catName).getAsBoolean();
                        boolean p2V = p2Val.has(catName) && p2Val.get(catName).getAsBoolean();

                        document.add(new Paragraph(catName.toUpperCase() + ":"));
                        document.add(new Paragraph("  - Joueur 1: " + p1A + (p1V ? " (Valide)" : " (Invalide)")));
                        document.add(new Paragraph("  - Joueur 2: " + p2A + (p2V ? " (Valide)" : " (Invalide)")));
                        document.add(new Paragraph(" "));
                    }
                }

                document.close();

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export réussi");
                alert.setHeaderText(null);
                alert.setContentText("Les résultats ont été exportés avec succès !");
                alert.showAndWait();

            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText("Erreur lors de l'export PDF");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        }
    }
}
