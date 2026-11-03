package com.example.apptwo.ui;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.SystemData;
import com.example.planning.PendingOrderQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link PendingOrdersUI}, the back-office screen of the pending-order queue (USEI03).
 */
class PendingOrdersUITest {

    /** Reference time typed in most tests: O00002 (10:00) is overdue, the others are on time. */
    private static final String NOW = "2026-10-06 11:00\n";

    private SystemData data;
    private PendingOrderQueue queue;

    @BeforeEach
    void setUp() {
        data = new SystemData();
        addOrder("O00001", "C0001", "2026-10-06T18:30");
        addOrder("O00002", "C0002", "2026-10-06T10:00");
        addOrder("O00003", "C0001", "2026-10-06T12:00");
        addOrder("O00004", "C0002", "2026-10-07T09:00");
        queue = PendingOrderQueue.from(data);
    }

    private void addOrder(String id, String customer, String deadline) {
        Order order = new Order(id, customer, LocalDateTime.parse(deadline));
        order.addItem(new OrderItem("Item", "Shop", 1.0, 1.0, false));
        data.getOrders().put(id, order);
    }

    /** Runs the screen with the given typed lines and returns what was printed. */
    private String run(String typed) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new PendingOrdersUI(
                new Scanner(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                queue).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Returns the printed line that contains the text, or "" if there is none. */
    private static String lineWith(String output, String text) {
        for (String line : output.split("\\R")) {
            if (line.contains(text)) {
                return line;
            }
        }
        return "";
    }

    @Test
    @DisplayName("USEI03 AC1 - lists every pending order, earliest deadline first")
    void ac1ListsEarliestDeadlineFirst() {
        String output = run(NOW + "1\n0\n");
        assertTrue(output.contains("4 order(s)"));
        assertTrue(output.indexOf("O00002 |") < output.indexOf("O00003 |"));
        assertTrue(output.indexOf("O00003 |") < output.indexOf("O00001 |"));
        assertTrue(output.indexOf("O00001 |") < output.indexOf("O00004 |"));
    }

    @Test
    @DisplayName("USEI03 AC2 - the listing marks overdue orders")
    void ac2ListingMarksOverdue() {
        String output = run(NOW + "1\n0\n");
        assertTrue(lineWith(output, "O00002 |").endsWith("OVERDUE"));
        assertTrue(lineWith(output, "O00003 |").endsWith("ON TIME"));
    }

    @Test
    @DisplayName("USEI03 AC2 - time window [from, to] with both limits included")
    void ac2TimeWindow() {
        String output = run(NOW + "2\n2026-10-06 12:00\n2026-10-06 18:30\n0\n");
        assertTrue(output.contains("O00003 |"));
        assertTrue(output.contains("O00001 |"));
        assertFalse(output.contains("O00002 |"));
        assertFalse(output.contains("O00004 |"));
    }

    @Test
    @DisplayName("USEI03 AC2 - time window with Enter: from the reference time to the end of that day")
    void ac2TimeWindowDefaults() {
        String output = run(NOW + "2\n\n\n0\n");
        assertTrue(output.contains("O00003 |"));
        assertTrue(output.contains("O00001 |"));
        assertFalse(output.contains("O00002 |"));
        assertFalse(output.contains("O00004 |"));
    }

    @Test
    @DisplayName("USEI03 AC2 - orders due in the next 60 minutes by default (late orders left out)")
    void ac2NextMinutesDefault() {
        String output = run(NOW + "3\n\n0\n");
        assertTrue(output.contains("O00003 |"));
        assertFalse(output.contains("O00001 |"));
        assertFalse(output.contains("O00002 |"));
    }

    @Test
    @DisplayName("USEI03 AC2 - orders due in the next N minutes")
    void ac2NextMinutes() {
        String output = run(NOW + "3\n500\n0\n");
        assertTrue(output.contains("O00003 |"));
        assertTrue(output.contains("O00001 |"));
        assertFalse(output.contains("O00004 |"));
    }

    @Test
    @DisplayName("USEI03 AC2 - orders of one customer, earliest first")
    void ac2ByCustomer() {
        String output = run(NOW + "4\nC0001\n0\n");
        assertTrue(output.indexOf("O00003 |") < output.indexOf("O00001 |"));
        assertFalse(output.contains("O00002 |"));
        assertFalse(output.contains("O00004 |"));
    }

    @Test
    @DisplayName("USEI03 AC2 - overdue orders are listed apart and stay in the queue")
    void ac2Overdue() {
        String output = run(NOW + "5\n0\n");
        assertTrue(output.contains("O00002 |"));
        assertFalse(output.contains("O00003 |"));
        assertEquals(4, queue.size());
    }

    @Test
    @DisplayName("USEI03 AC2 - the filters do not change the queue")
    void ac2FiltersDoNotChangeTheQueue() {
        run(NOW + "1\n2\n\n\n3\n\n4\nC0001\n5\n6\nO00001\n0\n");
        assertEquals(4, queue.size());
    }

    @Test
    @DisplayName("USEI03 AC3 - finds a pending order by id")
    void ac3FindById() {
        String output = run(NOW + "6\nO00004\n0\n");
        assertTrue(output.contains("O00004 | C0002 | 2026-10-07 09:00"));
    }

    @Test
    @DisplayName("USEI03 AC3 - an unknown id is reported")
    void ac3FindUnknownId() {
        assertTrue(run(NOW + "6\nO99999\n0\n").contains("Order not found in the pending queue: O99999"));
    }

    @Test
    void emptyQueueSaysSoWithoutAskingTheReferenceTime() {
        queue = new PendingOrderQueue();
        String output = run("");
        assertTrue(output.contains("No pending orders."));
        assertFalse(output.contains("Reference time"));
    }

    @Test
    void filterWithoutResultsSaysSo() {
        assertTrue(run(NOW + "4\nC9999\n0\n").contains("No orders found."));
    }

    @Test
    void invalidReferenceTimeGoesBack() {
        String output = run("yesterday\n");
        assertTrue(output.contains("Invalid date and time: 'yesterday'. Use yyyy-MM-dd HH:mm."));
        assertFalse(output.contains("1 - List"));
    }

    @Test
    void enterUsesTheCurrentTimeAsReference() {
        assertTrue(run("\n0\n").contains("1 - List all pending orders"));
    }

    @Test
    void windowStartAfterEndIsReported() {
        String output = run(NOW + "2\n2026-10-06 18:00\n2026-10-06 12:00\n0\n");
        assertTrue(output.contains("Error: The start of the window"));
    }

    @Test
    void textMinutesAreReported() {
        assertTrue(run(NOW + "3\nabc\n0\n").contains("Invalid number: 'abc'."));
    }

    @Test
    void negativeMinutesAreReported() {
        assertTrue(run(NOW + "3\n-5\n0\n").contains("Error: The window cannot be negative"));
    }

    @Test
    void blankCustomerIsReported() {
        assertTrue(run(NOW + "4\n\n0\n").contains("Error: The customer id cannot be null or blank."));
    }

    @Test
    void invalidOptionIsReported() {
        assertTrue(run(NOW + "9\n0\n").contains(BackOfficeConsoleUI.INVALID_OPTION));
    }

    @Test
    void endOfInputGoesBack() {
        // Must return instead of waiting forever when there is no more input.
        assertTrue(run(NOW).contains("0 - Back"));
    }
}
