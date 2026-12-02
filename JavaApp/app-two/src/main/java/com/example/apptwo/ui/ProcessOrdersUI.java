package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.delivery.OrderProcessingService;
import com.example.delivery.OrderToProcess;
import com.example.delivery.PlannedStop;
import com.example.delivery.ProcessingResult;
import com.example.delivery.RobotAssignment;
import com.example.delivery.SubOrderLoad;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Screen of the orders to process (USLP17), back-office option 14.
 *
 * <p>Lists the orders in verification (AC1), plans the chosen one, shows the plan of each robot and asks for
 * confirmation (AC9, A7); a cancelled order is cancelled at once (AC8). Only reads and prints: the rules are
 * in {@link OrderProcessingService}.</p>
 */
public class ProcessOrdersUI {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final OrderProcessingService service;
    private final Scanner scanner;
    private final PrintStream out;
    private final Supplier<LocalDateTime> now;

    /**
     * Creates the screen.
     *
     * @param service service that plans, processes and cancels the orders
     * @param scanner where the input is read from
     * @param out     where the messages are written to
     * @param now     gives the time of the processing (the clock, or a fixed time in the tests)
     */
    public ProcessOrdersUI(OrderProcessingService service, Scanner scanner, PrintStream out,
                           Supplier<LocalDateTime> now) {
        this.service = service;
        this.scanner = scanner;
        this.out = out;
        this.now = now;
    }

    /**
     * Runs the screen. Enter goes back; errors are written as "Error: ...".
     */
    public void run() {
        try {
            List<OrderToProcess> orders = service.ordersToProcess();
            if (orders.isEmpty()) {
                out.println("There are no orders to process.");
                return;
            }
            out.println("\nOrders in verification and processing:");
            for (int i = 0; i < orders.size(); i++) {
                OrderToProcess o = orders.get(i);
                out.println((i + 1) + ". " + o.orderId() + "  " + o.deliveryTime().format(TIME) + "  "
                        + o.customerName() + "  level " + levelText(o.spot().level()) + ", near " + o.spotName());
            }
            int chosen = readChoice(orders.size());
            if (chosen < 0) {
                return;
            }

            ProcessingResult result = service.plan(orders.get(chosen), now.get());
            if (!result.processed()) {
                service.cancel(result);
                out.println(service.message(result));
                return;
            }

            showPlan(result);
            out.print("Confirm the processing? (y/n): ");
            String answer = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            if (!answer.toLowerCase(Locale.ROOT).equals("y")) {
                out.println("Nothing was saved. The order stays in verification.");
                return;
            }
            service.confirm(result);
            out.println(service.message(result));
        } catch (IllegalArgumentException | DaoException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /** AC3, AC9: the number of robots and, for each one, its products and its stops with time and battery. */
    private void showPlan(ProcessingResult result) {
        out.println("\nThe order needs " + result.assignments().size() + " robot(s).");
        for (RobotAssignment a : result.assignments()) {
            out.println("\nPlan of " + a.robot().robotId() + " (station " + a.robot().stationId() + "):");
            out.println("  Carries: " + products(a.load()));
            for (PlannedStop s : a.plan().stops()) {
                out.println("  " + s.time().format(HOUR) + "  " + label(s, a)
                        + "  level " + levelText(s.stop().point().level())
                        + "  " + String.format(Locale.ROOT, "%.1f%%", s.battery()));
            }
        }
    }

    /** Text of a stop of the plan. */
    private static String label(PlannedStop s, RobotAssignment a) {
        return switch (s.stop().type()) {
            case START -> "Start at station " + a.robot().stationId();
            case SHOP -> "Shop " + s.stop().name();
            case ELEVATOR_IN -> s.stop().name() + " (enter)";
            case ELEVATOR_OUT -> s.stop().name() + " (exit)";
            case DELIVERY -> "Delivery near " + s.stop().name();
            case END -> "Back at station " + a.robot().stationId();
        };
    }

    /** "2 x Milk 1L, 1 x Yogurt" */
    private static String products(SubOrderLoad load) {
        List<String> parts = new ArrayList<>();
        for (SubOrderLoad.Item item : load.items()) {
            parts.add(item.quantity() + " x " + item.line().productName());
        }
        return String.join(", ", parts);
    }

    /**
     * Asks for the number of an order until it is valid.
     *
     * @return the index (from 0), or -1 if the user pressed Enter or the input ended
     */
    private int readChoice(int size) {
        while (true) {
            out.print("Choose an order (Enter to go back): ");
            if (!scanner.hasNextLine()) {
                return -1;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return -1;
            }
            try {
                int number = Integer.parseInt(line);
                if (number >= 1 && number <= size) {
                    return number - 1;
                }
            } catch (NumberFormatException e) {
                // asked again below
            }
            out.println("Invalid option.");
        }
    }

    /** Level without useless zeros: 0.0 -> "0", 0.5 -> "0.5". */
    private static String levelText(double level) {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }
}