package com.example.appone;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * ShopRobot Desktop Application.
 *
 * <p>Entry point for the JavaFX application.
 * Delegates directly to the login screen on startup.</p>
 */
public class ShopRobotApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        new LoginApp().start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
