package com.example.appone.ui;

import com.example.dao.LevelDao;
import com.example.dao.ShopDao;
import com.example.domain.Level;
import com.example.domain.Shop;

import java.util.List;
import java.util.Scanner;

/**
 * Console screen that lists the levels of the shopping and, for the level
 * chosen by the user, the names of its shops.
 *
 * <p>Implements USLP04. Data is obtained through the DAO interfaces, so this
 * class does not depend on how the data is stored.</p>
 */
public class ListShopsUI {

    private final LevelDao levelDao;
    private final ShopDao shopDao;

    /**
     * Creates the screen.
     *
     * @param levelDao source of the levels
     * @param shopDao  source of the shops
     */
    public ListShopsUI(LevelDao levelDao, ShopDao shopDao) {
        this.levelDao = levelDao;
        this.shopDao = shopDao;
    }

    /**
     * Runs the screen: lists the levels, reads the choice and shows the shops
     * of the chosen level. Returns when the shops have been shown, when the
     * user chooses to go back, or immediately if there are no levels.
     *
     * @param scanner the scanner used to read the user input
     */
    public void run(Scanner scanner) {
        List<Level> levels = levelDao.findAll();

        if (levels.isEmpty()) {
            System.out.println("\nNo levels available.");
            return;
        }

        Level selected = chooseLevel(levels, scanner);
        if (selected != null) {
            showShops(selected);
        }
    }

    /**
     * Shows the numbered list of levels and asks the user to choose one.
     * Keeps asking until a valid option is entered.
     *
     * @param levels  the levels to choose from (never empty)
     * @param scanner the scanner used to read the user input
     * @return the chosen level, or {@code null} if the user chose to go back
     */
    private Level chooseLevel(List<Level> levels, Scanner scanner) {
        while (true) {
            System.out.println("\n--- Levels ---");
            for (int i = 0; i < levels.size(); i++) {
                System.out.println((i + 1) + ". " + describe(levels.get(i)));
            }
            System.out.println("0. Back");
            System.out.print("Choose a level: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            if (choice == 0) {
                return null;
            }
            if (choice >= 1 && choice <= levels.size()) {
                return levels.get(choice - 1);
            }
            System.out.println("Invalid option! Please try again.");
        }
    }

    /**
     * Prints the names of the shops of a level, or a message if it has none.
     *
     * @param level the level whose shops are shown
     */
    private void showShops(Level level) {
        List<Shop> shops = shopDao.findByLevel(level.getNumber());

        System.out.println("\n--- Shops on " + describe(level) + " ---");
        if (shops.isEmpty()) {
            System.out.println("No shops on this level.");
            return;
        }
        for (Shop shop : shops) {
            System.out.println("- " + shop.getName());
        }
    }

    /**
     * Builds the text used to present a level to the user.
     *
     * @param level the level to describe
     * @return "Level N - name", or just "Level N" if the level has no name
     */
    private String describe(Level level) {
        if (level.getName() == null) {
            return "Level " + level.getNumber();
        }
        return "Level " + level.getNumber() + " - " + level.getName();
    }
}