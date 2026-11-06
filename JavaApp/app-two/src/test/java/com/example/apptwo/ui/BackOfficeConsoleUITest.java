package com.example.apptwo.ui;

import com.example.apptwo.importer.ShoppingImporter;
import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import com.example.dao.ShoppingImportDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link BackOfficeConsoleUI} (USLP05 - AC1) and its order options (USEI03, USEI04, USEI05).
 */
class BackOfficeConsoleUITest {

    /** Importer that saves nothing, so that these tests need no database (none in the nightly build). */
    private static final ShoppingImporter NO_DATABASE = new ShoppingImporter(new ShoppingImportDao() {
        @Override
        public void saveLevel(int locationId, int levelNumber) {
        }

        @Override
        public void saveShop(int locationId, String shopName, String shopType, int levelNumber,
                             List<double[]> polygon) {
        }
    });

    /** Runs the menu with the given typed lines and returns what was printed. */
    private String run(String typed) {
        return run(typed, new SystemData());
    }

    /** Runs the menu on the given data and returns what was printed. */
    private String run(String typed, SystemData data) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        BackOfficeConsoleUI ui = new BackOfficeConsoleUI(
                new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                NO_DATABASE, data);
        ui.start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void showsMenuAndExitsWithZero() {
        String output = run("0\n");
        assertTrue(output.contains("=== ShopRobot Back-Office ==="));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void invalidNumberShowsError() {
        assertTrue(run("9\n0\n").contains("Invalid option! Please try again."));
    }

    @Test
    void textShowsError() {
        assertTrue(run("abc\n0\n").contains("Invalid option! Please try again."));
    }

    @Test
    void importIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.IMPORT_FLAG, "false");
        try {
            assertTrue(run("1\n0\n").contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.IMPORT_FLAG);
        }
    }

    @Test
    void endOfInputStopsTheMenu() {
        // Must return instead of waiting forever when there is no more input.
        assertTrue(run("").contains("Option: "));
    }

    @Test
    void menuShowsTheOrderOptions() {
        String output = run("0\n");
        assertTrue(output.contains("3 - Pending orders queue"));
        assertTrue(output.contains("4 - Assign an order to one robot"));
        assertTrue(output.contains("5 - Split an order across robots"));
    }

    @Test
    void orderOptionsWithoutOrdersSaySo() {
        String output = run("3\n4\n5\n0\n");
        assertEquals(3, output.split("No pending orders\\.", -1).length - 1);
    }

    @Test
    @DisplayName("USEI03 AC3 - an order assigned in option 4 leaves the queue of option 3 and frees its station spot")
    void optionsShareTheQueueAndTheRobots() {
        SystemData data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 5, 0.0, 0.0));
        data.getRobots().put("R0001", new Robot("R0001", 60.0, 220.0, false, 95, Robot.READY, "S001"));
        Order order = new Order("O00001", "C0001", LocalDateTime.parse("2026-10-06T10:00"));
        order.addItem(new OrderItem("Item", "Shop", 5.0, 5.0, false));
        data.getOrders().put("O00001", order);

        String output = run("4\n\n\ny\n3\n2\n\n0\n", data);

        assertTrue(output.contains("Order O00001 assigned to robot R0001"));
        assertTrue(output.contains("No pending orders."));
        assertTrue(output.contains("S001 - North | capacity 5 | occupied 0 | free 5"));
    }
}