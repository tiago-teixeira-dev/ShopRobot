package com.example.appone;

import com.example.appone.ui.ShoppingConsoleUI;

/**
 * Entry point of the Application.
 *
 * <p>Launches the text-based console UI directly.</p>
 */
public class  Main {

    /**
     * Starts the Console UI.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        ShoppingConsoleUI ui = new ShoppingConsoleUI();
        ui.start();
    }
}