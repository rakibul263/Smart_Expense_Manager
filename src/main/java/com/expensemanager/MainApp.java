package com.expensemanager;

import com.expensemanager.util.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        try {
            DBConnection.initializeDatabase(); // Ensure DB is ready
            setRoot("view/login"); // Load login screen initially
        } catch (Exception e) {
            e.printStackTrace(); // Print full error to console
            System.err.println("FATAL ERROR: Failed to initialize application.");
        }

        primaryStage.setTitle("Smart Expense Manager");
        primaryStage.setMaximized(true); // Force full screen (maximized)
        primaryStage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource(fxml + ".fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(MainApp.class.getResource("/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
