package com.example.apptwo.ui;

import com.example.dao.OrderProcessingDao;
import com.example.delivery.AvailableRobot;
import com.example.delivery.Elevator;
import com.example.delivery.MallPoint;
import com.example.delivery.OrderLine;
import com.example.delivery.OrderProcessingService;
import com.example.delivery.OrderToProcess;
import com.example.delivery.RobotAssignment;
import com.example.notification.EmailSender;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests of the screen of the orders to process (USLP17, back-office option 14),
 * with a fake DAO and a fake email in memory.
 */
class ProcessOrdersUITest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 10, 0);
    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);
    private static final MallPoint SPOT = new MallPoint(0, -8.6530, 41.1800);
    private static final MallPoint ZARA = new MallPoint(0, -8.6555, 41.1800);
    private static final MallPoint STATION = new MallPoint(0, -8.6560, 41.1800);
    private static final OrderToProcess ORDER = new OrderToProcess("O0012", "Ana Silva", "ana@mail.com",
            NOW.minusHours(1), DELIVERY, "FNAC", SPOT);

    /** Fake DAO: one order with 2 units of milk, one robot with 80%, no elevators. */
    private static class FakeDao implements OrderProcessingDao {
        List<OrderToProcess> orders = List.of(ORDER);
        int stock = 10;
        boolean processedSaved;
        String cancelReason;

        @Override
        public List<OrderToProcess> findOrdersToProcess() {
            return orders;
        }

        @Override
        public List<OrderLine> findLines(String orderId) {
            return List.of(new OrderLine(1, "P1", "Milk 1L", 2, 1, 1, false, stock, "Zara", ZARA));
        }

        @Override
        public List<AvailableRobot> findFreeRobots(LocalDateTime start, LocalDateTime end) {
            return List.of(new AvailableRobot("R0002", 80, 25, 80, false, "S001", STATION));
        }

        @Override
        public boolean isRobotFree(String robotId, LocalDateTime start, LocalDateTime end) {
            return true;
        }

        @Override
        public List<Elevator> findElevators() {
            return List.of();
        }

        @Override
        public void saveProcessed(OrderToProcess order, List<RobotAssignment> assignments) {
            processedSaved = true;
        }

        @Override
        public void saveCancelled(String orderId, String reason) {
            cancelReason = reason;
        }
    }

    /** Fake email: keeps the bodies sent. */
    private static class FakeEmail implements EmailSender {
        final List<String> bodies = new ArrayList<>();

        @Override
        public void send(String to, String subject, String body) {
            bodies.add(body);
        }
    }

    private final FakeDao dao = new FakeDao();
    private final FakeEmail email = new FakeEmail();

    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new ProcessOrdersUI(new OrderProcessingService(dao, email), new Scanner(input), out, () -> NOW).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** AC1: the orders are listed and one is chosen by its number. */
    @Test
    void AC1_ordersListedAndChosen() {
        String output = run("1\nn\n");

        assertTrue(output.contains("1. O0012"));
        assertTrue(output.contains("Ana Silva"));
        assertTrue(output.contains("Confirm the processing? (y/n): "));
    }

    /** AC9: the plan of each robot is shown before the confirmation: stops, time and battery. */
    @Test
    void AC9_planOfEachRobotIsShown() {
        String output = run("1\nn\n");

        assertTrue(output.contains("The order needs 1 robot(s)."));
        assertTrue(output.contains("Plan of R0002 (station S001):"));
        assertTrue(output.contains("Delivery"));
        assertTrue(output.contains("15:00"));
        assertTrue(output.contains("%"));
    }

    /** A7: answering n saves nothing and the order stays in verification. */
    @Test
    void answerNoSavesNothing() {
        String output = run("1\nn\n");

        assertFalse(dao.processedSaved);
        assertTrue(email.bodies.isEmpty());
        assertTrue(output.contains("Nothing was saved. The order stays in verification."));
    }

    /** AC7, AC9: answering y saves the order, emails the customer and shows the same message. */
    @Test
    void AC7_answerYesProcessesTheOrder() {
        String output = run("1\ny\n");

        assertTrue(dao.processedSaved);
        assertEquals(1, email.bodies.size());
        assertTrue(output.contains(email.bodies.get(0)));
        assertTrue(output.contains("will be delivered on 2026-12-05 at 15:00"));
    }

    /** AC8, AC9: an order that cannot be fulfilled is cancelled without a question, and the reason is shown. */
    @Test
    void AC8_orderIsCancelledWithTheReason() {
        dao.stock = 1;

        String output = run("1\n");

        assertEquals("There is not enough stock of Milk 1L.", dao.cancelReason);
        assertEquals(1, email.bodies.size());
        assertTrue(output.contains("Order O0012 cannot be fulfilled: There is not enough stock of Milk 1L."));
        assertFalse(output.contains("Confirm the processing?"));
    }

    /** No order in verification. */
    @Test
    void noOrdersToProcess() {
        dao.orders = List.of();

        assertTrue(run("").contains("There are no orders to process."));
    }

    /** Wrong input is refused and asked again. */
    @Test
    void invalidOptionAsksAgain() {
        String output = run("abc\n9\n1\nn\n");

        assertTrue(output.contains("Invalid option."));
        assertTrue(output.contains("Plan of R0002"));
    }

    /** Enter goes back without processing. */
    @Test
    void enterGoesBack() {
        String output = run("\n");

        assertFalse(output.contains("Plan of"));
        assertFalse(dao.processedSaved);
    }
}