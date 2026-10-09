package com.example.appone.ui;

import java.util.Scanner;

/**
 * Text-based user interface for the ShopRobot application.
 *
 * <p>Provides a simple console menu for users to interact with the system.
 * Implements the requirements for USLP03 (Shopping Front-Office).</p>
 */
public class ShoppingConsoleUI {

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
                System.out.println("\n[Executing: View Stores...]");
                // TODO: Chamar o controlador adequado para listar as lojas a partir da base de dados (JDBC)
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
}
