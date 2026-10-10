package com.example.appone.ui;

import java.util.Scanner;
import com.example.dao.DaoException;
import com.example.dao.DatabaseConfig;
import com.example.dao.JdbcLevelDao;
import com.example.dao.JdbcShopDao;
import com.example.dao.SampleDataLoader;

/**
 * Text-based user interface for the ShopRobot application.
 *
 * <p>Provides a simple console menu for users to interact with the system.
 * Implements the requirements for USLP03 (Shopping Front-Office).</p>
 */
public class ShoppingConsoleUI {

    /**
     * Feature flag for USLP04 (list the stores of a level). Can be disabled with
     * {@code -Dfeature.listShops=false}.
     */
    private static final boolean LIST_SHOPS_ENABLED =
            Boolean.parseBoolean(System.getProperty("feature.listShops", "true"));
    /**
     * Starts the interactive console loop.
     * Displays the main menu and processes user input until the exit option (0) is chosen.
     */
    public void start() {
        Scanner scanner = new Scanner(System.in);
        int option = -1;

        System.out.println("=========================================");
        System.out.println("       WELCOME TO SHOPROBOT            ");
        System.out.println("=========================================");

        while (option != 0) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. View Stores");
            System.out.println("2. Place Order");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            try {
                option = Integer.parseInt(scanner.nextLine().trim());
                processOption(option, scanner);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
        
        scanner.close();
    }

    /**
     * Processes the selected menu option.
     *
     * @param option  the numeric option chosen by the user
     * @param scanner the scanner to read further input if needed
     */
    private void processOption(int option, Scanner scanner) {
        switch (option) {
            case 1:
                if (LIST_SHOPS_ENABLED) {
                    listShops(scanner);
                } else {
                    System.out.println("\nThis feature is not available yet.");
                }
                break;
            case 2:
                System.out.println("\n[Executing: Place Order...]");
                // TODO: Chamar o controlador adequado para fazer um pedido
                break;
            case 0:
                System.out.println("\nThank you for using ShopRobot. See you soon!");
                break;
            default:
                System.out.println("\nInvalid option! Please try again.");
        }
    }
    /**
     * Shows the levels and the shops of the chosen level (USLP04).
     *
     * <p>The sample data is loaded first, as a temporary solution until the
     * shopping data is imported (USLP06).</p>
     *
     * @param scanner the scanner used to read the user input
     */
    private void listShops(Scanner scanner) {
        try {
            SampleDataLoader.load(DatabaseConfig.getDataSource());
            new ListShopsUI(
                    new JdbcLevelDao(DatabaseConfig.getDataSource()),
                    new JdbcShopDao(DatabaseConfig.getDataSource())
            ).run(scanner);
        } catch (DaoException e) {
            System.out.println("\nError: could not read the stores from the database.");
        }
    }
}
