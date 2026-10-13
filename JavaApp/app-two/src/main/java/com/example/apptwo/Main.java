package com.example.apptwo;

import com.example.apptwo.ui.BackOfficeConsoleUI;
import com.example.dao.DaoException;
import com.example.dao.DatabaseConfig;

/**
 * Entry point of the Back-Office Application.
 *
 * <p>Launches the text-based console UI used by the Retailer Administrator.</p>
 */
public class Main {

    /**
     * Starts the Back-Office Console UI.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            DatabaseConfig.checkConnection();
        } catch (DaoException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        BackOfficeConsoleUI ui = new BackOfficeConsoleUI();
        ui.start();
    }
}