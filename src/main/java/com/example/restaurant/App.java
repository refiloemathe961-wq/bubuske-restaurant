package com.example.restaurant.app;

import com.example.restaurant.controller.MainController;
import com.example.restaurant.database.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        // Test DB connection on startup
        DatabaseManager.initDatabase();

        primaryStage.setTitle("Kasi Kota");
        primaryStage.setResizable(true);
        showLoginView();
        primaryStage.show();
    }

    public static void showLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    App.class.getResource(
                            "/com/example/restaurant/login-view.fxml"));
            Scene scene = new Scene(loader.load(), 480, 620);
            primaryStage.setTitle("Kasi Kota — Login");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(340);
            primaryStage.setMinHeight(520);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void showMainView(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    App.class.getResource(
                            "/com/example/restaurant/main-view.fxml"));
            Scene scene = new Scene(loader.load(), 900, 680);
            MainController ctrl = loader.getController();
            ctrl.setUsername(username);
            primaryStage.setTitle(
                    "Kasi Kota — Welcome, " + username);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(700);
            primaryStage.setMinHeight(600);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}