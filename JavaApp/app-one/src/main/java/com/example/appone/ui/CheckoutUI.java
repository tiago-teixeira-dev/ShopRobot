package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.domain.CheckoutQuote;
import com.example.domain.CheckoutService;
import com.example.domain.Customer;
import com.example.domain.RobotEstimate;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Scanner;

/**
 * Checkout screen of the Shopping application (USLP16).
 *
 * <p>Only prints and reads: every rule is in {@link CheckoutService}.</p>
 */
public class CheckoutUI {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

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
     * Runs the checkout: checks the cart and shows the delivery estimate.
     */
    public void run() {
        if (customer == null) {
            out.println(CheckoutService.CUSTOMER_REQUIRED);
            return;
        }
        out.println();
        out.println("=== Checkout ===");
        try {
            showQuote(service.quote(customer.getCustomerId()));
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
        out.println("Earliest delivery: " + quote.earliestDelivery().format(DATE_TIME));
    }
}
