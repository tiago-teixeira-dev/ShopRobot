package com.example.appone;

import javafx.application.Application;

/**
 * Entry point of the ShopRobot Shopping App (front-office).
 *
 * <p>Launches the login screen directly.</p>
 */
public class Main {

    /**
     * Starts the JavaFX login screen.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        Application.launch(LoginApp.class, args);
    }
}