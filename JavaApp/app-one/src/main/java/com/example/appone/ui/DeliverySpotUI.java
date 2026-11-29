package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.domain.DeliverySpot;
import com.example.domain.DeliverySpotService;
import com.example.domain.MallPlaceOption;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Screen of the default delivery spot of the identified customer (USLP13).
 *
 * <p>Shows the current spot (AC2), asks the level (AC3) and then a place of that level (AC4),
 * saves it and shows the confirmation (AC1, AC5). Only prints and reads: the rules are in
 * {@link DeliverySpotService} and in the PL/SQL functions.</p>
 */
public class DeliverySpotUI {

    /** Value returned by {@link #readChoice} when the user goes back. */
    private static final int BACK = -1;

    private final DeliverySpotService service;
    private final String customerId;
    private final Scanner scanner;
    private final PrintStream out;

    /**
     * Creates the screen.
     *
     * @param service    service that reads and saves the spot
     * @param customerId id of the identified customer, for example "C0176"
     * @param scanner    where the input is read from
     * @param out        where the messages are written to
     */
    public DeliverySpotUI(DeliverySpotService service, String customerId, Scanner scanner, PrintStream out) {
        this.service = service;
        this.customerId = customerId;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Shows the current spot, then lets the customer choose a level and a place until a spot
     * is saved or the customer goes back. Errors are written as "Error: ..." and the screen ends.
     */
    public void run() {
        try {
            showCurrent();
            while (true) {
                List<Double> levels = service.levels();
                out.println("\nLevels:");
                for (int i = 0; i < levels.size(); i++) {
                    out.println((i + 1) + ". Level " + levelText(levels.get(i)));
                }
                int level = readChoice("Choose a level (Enter to go back): ", levels.size());
                if (level == BACK) {
                    return;
                }
                if (choosePlace(levels.get(level))) {
                    return;
                }
            }
        } catch (IllegalArgumentException | DaoException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /** Shows the current spot of the customer, or that there is none (AC2). */
    private void showCurrent() {
        Optional<DeliverySpot> current = service.current(customerId);
        if (current.isPresent()) {
            out.println("\nCurrent delivery spot in " + current.get().description());
        } else {
            out.println("\nYou have no delivery spot yet.");
        }
    }

    /**
     * Lists the places of a level and saves the chosen one (AC4, AC1, AC5).
     *
     * @param level level chosen by the customer
     * @return true if a spot was saved, false if the customer goes back to the levels
     */
    private boolean choosePlace(double level) {
        List<MallPlaceOption> places = service.placesOf(level);
        if (places.isEmpty()) {
            out.println("No places on this level.");
            return false;
        }
        out.println("\nPlaces on level " + levelText(level) + ":");
        for (int i = 0; i < places.size(); i++) {
            out.println((i + 1) + ". " + places.get(i).label());
        }
        int place = readChoice("Choose a place (Enter to go back): ", places.size());
        if (place == BACK) {
            return false;
        }
        DeliverySpot spot = service.choose(customerId, places.get(place));
        out.println(spot.confirmation());
        return true;
    }

    /**
     * Asks for a number of the list until it is valid. Enter, or the end of the input, goes back.
     *
     * @param prompt text of the question
     * @param size   number of options of the list
     * @return the index of the chosen option (from 0), or {@link #BACK}
     */
    private int readChoice(String prompt, int size) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                return BACK;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return BACK;
            }
            try {
                int number = Integer.parseInt(line);
                if (number >= 1 && number <= size) {
                    return number - 1;
                }
            } catch (NumberFormatException e) {
                // not a number: asked again below
            }
            out.println("Invalid option.");
        }
    }

    /**
     * Level without useless zeros: 0.0 -> "0", 0.5 -> "0.5", -1.0 -> "-1".
     *
     * @param level level number
     * @return the level as text
     */
    private static String levelText(double level) {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }
}