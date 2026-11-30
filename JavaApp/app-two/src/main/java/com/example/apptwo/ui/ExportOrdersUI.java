package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.export.ExportOrder;
import com.example.export.ExportRange;
import com.example.export.OrderExportService;

import java.io.PrintStream;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Screen of the export of the processed orders (USLP18), back-office option 15.
 *
 * <p>Asks the range of delivery dates (AC1), shows the processed orders and asks for confirmation
 * (AC2), then writes the four files (AC3 to AC7). Only reads and prints: the rules are in
 * {@link ExportRange} and {@link OrderExportService}.</p>
 */
public class ExportOrdersUI {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final OrderExportService service;
    private final Path folder;
    private final Scanner scanner;
    private final PrintStream out;

    /**
     * Creates the screen.
     *
     * @param service service that finds and exports the orders
     * @param folder  folder where the files are written
     * @param scanner where the input is read from
     * @param out     where the messages are written to
     */
    public ExportOrdersUI(OrderExportService service, Path folder, Scanner scanner, PrintStream out) {
        this.service = service;
        this.folder = folder;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Runs the export. Enter on the first date goes back; errors are written as "Error: ...".
     */
    public void run() {
        try {
            ExportRange range = readRange();
            if (range == null) {
                return;
            }
            List<ExportOrder> orders = service.find(range);
            if (orders.isEmpty()) {
                out.println("No processed orders in this range.");
                return;
            }
            out.println("\n" + orders.size() + " processed order(s) between " + range.from() + " and " + range.to() + ":");
            for (ExportOrder order : orders) {
                out.println("  " + order.orderId() + "  " + order.deliveryTime().format(TIME)
                        + "  " + order.customerName() + "  " + order.robots() + " robot(s)");
            }
            out.print("Write the files? (y/n): ");
            String answer = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            if (!answer.toLowerCase(Locale.ROOT).equals("y")) {
                out.println("Nothing was written.");
                return;
            }
            for (Path file : service.export(range, folder)) {
                out.println("Written: " + file);
            }
        } catch (IllegalArgumentException | IllegalStateException | DaoException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Asks the two dates until they form a valid range.
     *
     * @return the range, or null if the user pressed Enter on the first date
     */
    private ExportRange readRange() {
        while (true) {
            out.print("\nFrom (YYYY-MM-DD, Enter to go back): ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String from = scanner.nextLine().trim();
            if (from.isEmpty()) {
                return null;
            }
            out.print("To (YYYY-MM-DD): ");
            String to = scanner.hasNextLine() ? scanner.nextLine() : "";
            try {
                return ExportRange.parse(from, to);
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }
}