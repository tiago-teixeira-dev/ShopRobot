package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.dao.OrderExportDao;
import com.example.export.CsvExportWriter;
import com.example.export.ExportOrder;
import com.example.export.ExportRange;
import com.example.export.ExportRobot;
import com.example.export.ExportStation;
import com.example.export.ExportStop;
import com.example.export.ExportSubOrder;
import com.example.export.OrderExportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the export screen of the back-office (USLP18) with a fake DAO in memory and a temporary folder.
 */
class ExportOrdersUITest {

    @TempDir
    Path folder;

    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);

    /**
     * Fake DAO: one processed order with one sub-order, unless it is empty or fails.
     */
    private static class FakeDao implements OrderExportDao {
        boolean empty;
        boolean fail;

        @Override
        public List<ExportOrder> findOrders(ExportRange range) {
            if (fail) {
                throw new DaoException("Error calling fn_get_export_orders", new SQLException());
            }
            return empty ? List.of() : List.of(new ExportOrder("O0012", DELIVERY, "Ana Silva", 2));
        }

        @Override
        public List<ExportSubOrder> findSubOrders(ExportRange range) {
            return empty ? List.of() : List.of(new ExportSubOrder("O0012", 31,
                    LocalDateTime.of(2026, 12, 5, 13, 41), DELIVERY, "R0002", "Ana Silva", "ana.silva@mail.com"));
        }

        @Override
        public List<ExportStop> findStops(ExportRange range) {
            return List.of(new ExportStop("O0012", 31, 1, "delivery", "FNAC", 0, -8.6548434, 41.181305, DELIVERY));
        }

        @Override
        public List<ExportRobot> findRobots(ExportRange range) {
            return List.of(new ExportRobot("R0002", 87, "READY", "S001", 0.0, -8.656, 41.18, 25, 80, false));
        }

        @Override
        public List<ExportStation> findStations(ExportRange range) {
            return List.of(new ExportStation("S001", "Station North", 0, -8.656, 41.18, 10));
        }
    }

    private final FakeDao dao = new FakeDao();

    /**
     * Runs the screen with the given input and returns what it printed.
     */
    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        OrderExportService service = new OrderExportService(dao, new CsvExportWriter());
        new ExportOrdersUI(service, folder, new Scanner(input), out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** Number of files in the folder. */
    private long files() throws IOException {
        try (Stream<Path> list = Files.list(folder)) {
            return list.count();
        }
    }

    /**
     * Tests that the orders of the range are shown and the confirmation is asked (AC1, AC2).
     */
    @Test
    void AC2_ordersShownAndConfirmationAsked() throws IOException {
        String output = run("2026-12-05\n2026-12-06\nn\n");

        assertTrue(output.contains("1 processed order(s) between 2026-12-05 and 2026-12-06:"));
        assertTrue(output.contains("O0012"));
        assertTrue(output.contains("Ana Silva"));
        assertTrue(output.contains("Write the files? (y/n): "));
        assertTrue(output.contains("Nothing was written."));
        assertEquals(0, files());
    }

    /**
     * Tests that the answer y writes the four files and lists them (AC3).
     */
    @Test
    void AC3_answerYesWritesTheFourFiles() throws IOException {
        String output = run("2026-12-05\n2026-12-06\ny\n");

        assertEquals(4, files());
        assertTrue(output.contains("Written: "));
        assertTrue(output.contains("export-orders-robot.csv"));
        assertTrue(output.contains("export-stations.csv"));
    }

    /**
     * Tests that a folder typed after the answer y is used instead of the default one (forum, 09/12).
     */
    @Test
    void AC3_folderTypedIsUsed() throws IOException {
        Path other = folder.resolve("other");

        String output = run("2026-12-05\n2026-12-06\ny\n" + other + "\n");

        try (Stream<Path> list = Files.list(other)) {
            assertEquals(4, list.count());
        }
        assertEquals(1, files());   // only the new folder is in the default one
        assertTrue(output.contains("Folder (Enter for "));
        assertTrue(output.contains("Written: " + other));
    }

    /**
     * Tests the message of a range without processed orders; no question is asked.
     */
    @Test
    void noOrdersInTheRange() {
        dao.empty = true;

        String output = run("2026-12-05\n2026-12-06\n");

        assertTrue(output.contains("No processed orders in this range."));
        assertFalse(output.contains("Write the files?"));
    }

    /**
     * Tests that an invalid date is refused and the dates are asked again.
     */
    @Test
    void invalidDateAsksAgain() {
        String output = run("abc\n2026-12-06\n2026-12-05\n2026-12-06\nn\n");

        assertTrue(output.contains("Invalid date: use YYYY-MM-DD."));
        assertTrue(output.contains("1 processed order(s)"));
    }

    /**
     * Tests that a start date after the end date is refused and the dates are asked again.
     */
    @Test
    void fromAfterToAsksAgain() {
        String output = run("2026-12-06\n2026-12-05\n2026-12-05\n2026-12-06\nn\n");

        assertTrue(output.contains("The start date must not be after the end date."));
        assertTrue(output.contains("1 processed order(s)"));
    }

    /**
     * Tests that Enter on the first date goes back without writing.
     */
    @Test
    void enterGoesBack() throws IOException {
        String output = run("\n");

        assertFalse(output.contains("processed order(s)"));
        assertEquals(0, files());
    }

    /**
     * Tests that a database error is shown.
     */
    @Test
    void databaseErrorIsShown() {
        dao.fail = true;

        String output = run("2026-12-05\n2026-12-06\n");

        assertTrue(output.contains("Error: Error calling fn_get_export_orders"));
    }
}