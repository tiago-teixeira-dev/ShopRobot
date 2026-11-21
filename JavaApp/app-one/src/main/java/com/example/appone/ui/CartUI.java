package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.domain.CartLine;
import com.example.domain.CartService;
import com.example.domain.CartShopLevel;
import com.example.domain.CartView;
import com.example.domain.RobotEstimate;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/**
 * Screen of the shopping cart of the identified customer (USLP12).
 *
 * <p>Only prints and reads: every rule (totals, robots, delivery time) is in {@link CartService}.</p>
 */
public class CartUI {

    private final CartService service;
    private final String customerId;
    private final Scanner scanner;
    private final PrintStream out;

    /**
     * Creates the screen.
     *
     * @param service    service that reads and changes the cart
     * @param customerId id of the identified customer, for example "C0176"
     * @param scanner    where the input is read from
     * @param out        where the messages are written to
     */
    public CartUI(CartService service, String customerId, Scanner scanner, PrintStream out) {
        this.service = service;
        this.customerId = customerId;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Shows the cart (AC1, AC4, AC5 and AC6) and lets the customer remove a product (AC2),
     * empty the cart (AC3) or go back. The cart is shown again after each change.
     * Errors are written as "Error: ..." and the screen ends (D13).
     */
    public void run() {
        try {
            while (true) {
                CartView view = service.view(customerId);
                if (view.isEmpty()) {
                    out.println("\nYour cart is empty.");
                    return;
                }
                show(view);
                out.println("\n(r) remove a product   (e) empty the cart   (b) back");
                out.print("Choose an option: ");
                String answer = readLine();
                if (answer == null || answer.isBlank() || answer.trim().equalsIgnoreCase("b")) {
                    return;
                }
                switch (answer.trim().toLowerCase(Locale.ROOT)) {
                    case "r" -> removeProduct();
                    case "e" -> {
                        if (emptyCart()) {
                            return;
                        }
                    }
                    default -> out.println("Invalid option.");
                }
            }
        } catch (IllegalArgumentException | DaoException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /** Asks for the code of a product and removes its whole line (AC2, D10). */
    private void removeProduct() {
        out.print("Product code to remove: ");
        String text = readLine();
        long productId;
        try {
            productId = Long.parseLong(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            out.println("Invalid product code.");
            return;
        }
        out.println(service.removeItem(customerId, productId)
                ? "Product removed." : "That product is not in your cart.");
    }

    /**
     * Empties the cart after a confirmation, because it cannot be undone (AC3, D11).
     *
     * @return true if the cart was emptied
     */
    private boolean emptyCart() {
        out.print("Empty the whole cart? (y/n) ");
        String answer = readLine();
        if (answer == null || !answer.trim().equalsIgnoreCase("y")) {
            out.println("The cart was not changed.");
            return false;
        }
        service.emptyCart(customerId);
        out.println("Your cart is empty.");
        return true;
    }

    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    private void show(CartView view) {
        out.println("\n--- My Cart ---");
        Map<Long, BigDecimal> levels = new HashMap<>();
        for (CartShopLevel shop : view.shopLevels()) {
            levels.put(shop.shopId(), shop.levelNumber());
        }
        long currentShop = Long.MIN_VALUE;
        for (CartLine line : view.lines()) {
            if (line.shopId() != currentShop) {
                currentShop = line.shopId();
                BigDecimal level = levels.get(currentShop);
                out.println(line.shopName() + (level == null ? ""
                        : " (level " + level.stripTrailingZeros().toPlainString() + ")"));
            }
            out.println(String.format(Locale.ROOT, "  %d  %s  %d x %.2f = %.2f", line.productId(),
                    line.productName(), line.quantity(), line.price(), line.lineTotal()));
        }
        out.println();
        out.println(String.format(Locale.ROOT, "Total price: %.2f EUR", view.totals().totalPrice()));
        out.println(String.format(Locale.ROOT, "Regular products: %.1f kg, %.1f l",
                view.totals().regularWeight(), view.totals().regularVolume()));
        out.println(String.format(Locale.ROOT, "Refrigerated products: %.1f kg, %.1f l",
                view.totals().refrigeratedWeight(), view.totals().refrigeratedVolume()));
        RobotEstimate robots = view.robots();
        out.println("Robots needed: " + robots.totalRobots() + " (" + robots.regularRobots() + " regular, "
                + robots.refrigeratedRobots() + " refrigerated)");
        out.println(robots.accepted() ? "This order can be accepted."
                : "This order cannot be accepted: " + robots.reason() + ".");
        out.println("Estimated delivery time: " + view.deliveryMinutes() + " minutes ("
                + view.deliveryMinutes() / 60 + " h " + view.deliveryMinutes() % 60 + " min)");
    }
}
