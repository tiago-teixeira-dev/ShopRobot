package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.domain.CheckoutQuote;
import com.example.domain.CheckoutRules;
import com.example.domain.CheckoutService;
import com.example.domain.Customer;
import com.example.domain.RobotEstimate;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Scanner;

/**
 * Checkout screen of the Shopping application (USLP16).
 *
 * <p>Only prints and reads: every rule is in {@link CheckoutService}.</p>
 */
public class CheckoutUI {

    static final String NOT_CREATED = "The order was not created.";

    private final CheckoutService service;
    private final Customer customer;
    private final Scanner in;
    private final PrintStream out;

    /**
     * Creates the screen.
     *
     * @param service  the checkout rules
     * @param customer the identified customer, or null if nobody is identified
     * @param in       where the answers are read
     * @param out      where the screen is printed
     */
    public CheckoutUI(CheckoutService service, Customer customer, Scanner in, PrintStream out) {
        this.service = service;
        this.customer = customer;
        this.in = in;
        this.out = out;
    }

    /**
     * Runs the checkout: checks the cart, shows the delivery estimate and asks the delivery time.
     */
    public void run() {
        if (customer == null) {
            out.println(CheckoutService.CUSTOMER_REQUIRED);
            return;
        }
        out.println();
        out.println("=== Checkout ===");
        try {
            CheckoutQuote quote = service.quote(customer.getCustomerId());
            showQuote(quote);
            LocalDateTime deliveryTime = askDeliveryTime(quote);
            if (deliveryTime == null) {
                out.println(NOT_CREATED);
            }
            // The confirmation and the order are added in #328
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        } catch (DaoException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Prints the spot, the cart, the robots and the delivery estimate (AC4, AC5).
     */
    private void showQuote(CheckoutQuote quote) {
        out.println("Delivery spot: " + quote.spot().description());
        out.println("Products: " + quote.units() + " units from " + quote.view().shopsVisited() + " shops");
        out.println(String.format(Locale.ROOT, "Total price: %.2f EUR", quote.view().totals().totalPrice()));
        RobotEstimate robots = quote.view().robots();
        out.println("Robots needed: " + robots.totalRobots() + " (" + robots.regularRobots() + " regular, "
                + robots.refrigeratedRobots() + " refrigerated)");
        out.println("Estimated delivery time: " + quote.minutes() + " min ("
                + quote.view().shopsVisited() + " shops, " + quote.levelChanges() + " level changes)");
        out.println("Earliest delivery: " + quote.earliestDelivery().format(CheckoutRules.DATE_TIME));
    }

    /**
     * Asks the delivery time until it is accepted (AC6, AC7); Enter goes back.
     */
    private LocalDateTime askDeliveryTime(CheckoutQuote quote) {
        while (true) {
            out.print("Delivery time (HH:mm or yyyy-MM-dd HH:mm, Enter to go back): ");
            if (!in.hasNextLine()) {
                return null;
            }
            String text = in.nextLine().trim();
            if (text.isEmpty()) {
                return null;
            }
            try {
                return service.chooseDeliveryTime(quote, text);
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }
}
