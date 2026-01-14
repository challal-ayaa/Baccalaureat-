package com.bacplus;

import com.bacplus.views.MainMenuView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        MainMenuView mainMenu = new MainMenuView(primaryStage); // Make sure MainMenuView constructor accepts Stage
        Scene scene = mainMenu.getScene();

        primaryStage.setTitle("Baccalauréat+");
        primaryStage.setMaximized(true); // Start maximized as requested
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        ensureDatabaseExists();
        launch(args);
    }

    private static void ensureDatabaseExists() {
        String url = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "";

        try (java.sql.Connection conn = java.sql.DriverManager.getConnection(url, user, password);
                java.sql.Statement stmt = conn.createStatement()) {

            System.out.println("Connected to MySQL server. Checking database...");
            String createDbSql = "CREATE DATABASE IF NOT EXISTS BacPlusDB";
            stmt.executeUpdate(createDbSql);
            System.out.println("Database 'BacPlusDB' checked/created successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error initializing MySQL database: " + e.getMessage());
            System.err.println("Ensure MySQL (WAMP/XAMPP) is running on port 3306 with user 'root' and no password.");
        }
    }
}