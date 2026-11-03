package com.example.apptwo.ui;

import com.example.domain.Order;
import com.example.planning.PendingOrderQueue;

import java.io.PrintStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Back-office screen of the pending-order queue (USEI03, option 3 of the menu).
 *
 * <p>Asks once for the reference time ("now", decision D4 of USEI03), then shows a menu with the
 * queue and its filters. Every list comes from {@link PendingOrderQueue}; this class only reads the
 * answers and prints the orders, so the queue never changes here.</p>
 */
public class PendingOrdersUI {

    /** Minutes of the "next N minutes" filter when the user presses Enter. */
    static final int DEFAULT_MINUTES = 60;

    private final ConsoleInput input;
    private final PrintStream out;
    private final PendingOrderQueue queue;

    /**
     * Creates the screen.
     *
     * @param in    where the user's answers are read from
     * @param out   where the menu and the orders are written to
     * @param queue the pending orders, shared with the assignment options
     */
    public PendingOrdersUI(Scanner in, PrintStream out, PendingOrderQueue queue) {
        this.input = new ConsoleInput(in, out);
        this.out = out;
        this.queue = queue;
    }

    /**
     * Runs the screen until the user chooses to go back (option 0) or the input ends.
     * Returns at once if there are no pending orders or the reference time is invalid.
     */
    public void run() {
        if (queue.isEmpty()) {
            out.println("No pending orders.");
            return;
        }
        LocalDateTime now = input.readDateTime("Reference time",
                LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        if (now == null) {
            return;
        }
        boolean running = true;
        while (running) {
            printMenu(now);
            String option = input.readLine("Option: ");
            try {
                switch (option) {
                    case "1" -> printOrders(queue.toList(), now);
                    case "2" -> showTimeWindow(now);
                    case "3" -> showNextMinutes(now);
                    case "4" -> printOrders(queue.byCustomer(input.readLine("Customer id: ")), now);
                    case "5" -> printOrders(queue.overdue(now), now);
                    case "6" -> findById(now);
                    case "0", "" -> running = false;
                    default -> out.println(BackOfficeConsoleUI.INVALID_OPTION);
                }
            } catch (IllegalArgumentException e) {
                out.println("Error: " + e.getMessage());
            }
        }
    }

    /** Prints the menu of the screen. */
    private void printMenu(LocalDateTime now) {
        out.println();
        out.println("=== Pending orders: " + queue.size() + " | reference time " + now.format(ConsoleInput.DATE_TIME)
                + " ===");
        out.println("1 - List all pending orders");
        out.println("2 - Orders due in a time window");
        out.println("3 - Orders due in the next N minutes");
        out.println("4 - Orders of a customer");
        out.println("5 - Overdue orders");
        out.println("6 - Find an order by id");
        out.println("0 - Back");
    }

    /** Orders with deadline in [from, to]; Enter gives from = reference time and to = end of that day. */
    private void showTimeWindow(LocalDateTime now) {
        LocalDateTime from = input.readDateTime("From", now);
        if (from == null) {
            return;
        }
        LocalDateTime to = input.readDateTime("To", from.toLocalDate().atTime(LocalTime.of(23, 59)));
        if (to == null) {
            return;
        }
        printOrders(queue.dueBetween(from, to), now);
    }

    /** Orders due in [now, now + N minutes]; late orders are left out (D4). */
    private void showNextMinutes(LocalDateTime now) {
        Integer minutes = input.readInt("Minutes", DEFAULT_MINUTES);
        if (minutes != null) {
            printOrders(queue.dueWithin(now, Duration.ofMinutes(minutes)), now);
        }
    }

    /** Shows one pending order, or says that it is not pending. */
    private void findById(LocalDateTime now) {
        String orderId = input.readLine("Order id: ");
        Optional<Order> order = queue.find(orderId);
        if (order.isPresent()) {
            printOrders(List.of(order.get()), now);
        } else {
            out.println("Order not found in the pending queue: " + orderId);
        }
    }

    /** Prints one line per order, in the order received; overdue orders are marked OVERDUE (D11). */
    private void printOrders(List<Order> orders, LocalDateTime now) {
        if (orders.isEmpty()) {
            out.println("No orders found.");
            return;
        }
        out.println(orders.size() + " order(s), earliest deadline first:");
        for (Order order : orders) {
            out.println("  " + order.getOrderId() + " | " + order.getCustomerId()
                    + " | " + order.getDeliveryTime().format(ConsoleInput.DATE_TIME)
                    + " | " + order.getItems().size() + " item(s)"
                    + " | " + (PendingOrderQueue.isOverdue(order, now) ? "OVERDUE" : "ON TIME"));
        }
    }
}
