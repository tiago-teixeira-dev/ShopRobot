package com.example.export;

import com.example.dao.DaoException;
import com.example.dao.OrderExportDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests {@link OrderExportService} with the DAO mocked by Mockito and a temporary folder (USLP18).
 */
class OrderExportServiceTest {

    @TempDir
    Path folder;

    private OrderExportDao dao;
    private OrderExportService service;

    private final ExportRange range = ExportRange.parse("2026-12-05", "2026-12-06");
    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);

    /**
     * Mocks the DAO with one order, one sub-order, one stop, one robot and one station.
     */
    @BeforeEach
    void setUp() {
        dao = mock(OrderExportDao.class);
        service = new OrderExportService(dao, new CsvExportWriter());

        when(dao.findOrders(range)).thenReturn(List.of(
                new ExportOrder("O0012", DELIVERY, "Ana Silva", 1)));
        when(dao.findSubOrders(range)).thenReturn(List.of(
                new ExportSubOrder("O0012", 31, LocalDateTime.of(2026, 12, 5, 13, 41), DELIVERY,
                        "R0002", "Ana Silva", "ana.silva@mail.com")));
        when(dao.findStops(range)).thenReturn(List.of(
                new ExportStop("O0012", 31, 1, "com/example/delivery", "FNAC", 0, -8.6548434, 41.181305, DELIVERY)));
        when(dao.findRobots(range)).thenReturn(List.of(
                new ExportRobot("R0002", 87, "READY", "S001", 0.0, -8.656, 41.18, 25, 80, false)));
        when(dao.findStations(range)).thenReturn(List.of(
                new ExportStation("S001", "Station North", 0, -8.656, 41.18, 10)));
    }

    /**
     * Tests that the orders of the range are found and no file is written yet (AC1, AC2).
     */
    @Test
    void AC2_findReturnsTheOrdersAndWritesNothing() throws IOException {
        List<ExportOrder> orders = service.find(range);

        assertEquals(1, orders.size());
        assertEquals("O0012", orders.get(0).orderId());
        assertEquals(0, filesIn(folder));
    }

    /**
     * Tests that the export writes the four files with their names (AC3 to AC7).
     */
    @Test
    void AC3_exportWritesTheFourFiles() throws IOException {
        List<Path> written = service.export(range, folder);

        assertEquals(4, written.size());
        assertTrue(Files.exists(folder.resolve("export-orders-robot.csv")));
        assertTrue(Files.exists(folder.resolve("export-route.csv")));
        assertTrue(Files.exists(folder.resolve("export-robots.csv")));
        assertTrue(Files.exists(folder.resolve("export-stations.csv")));
        assertEquals("station_id;name;level;longitude;latitude;max_capacity\n"
                        + "S001;Station North;0;-8.65600000;41.18000000;10\n",
                Files.readString(folder.resolve("export-stations.csv")));
    }

    /**
     * Tests that a missing folder is created (A4).
     */
    @Test
    void missingFolderIsCreated() {
        Path exports = folder.resolve("exports");

        service.export(range, exports);

        assertTrue(Files.exists(exports.resolve("export-route.csv")));
    }

    /**
     * Tests that a range without processed orders writes no file.
     */
    @Test
    void noOrdersWritesNothing() throws IOException {
        when(dao.findSubOrders(range)).thenReturn(List.of());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.export(range, folder));

        assertEquals("No processed orders in this range.", e.getMessage());
        assertEquals(0, filesIn(folder));
    }

    /**
     * Tests that a new export replaces the files of the previous one (A4).
     */
    @Test
    void newExportReplacesTheOldFiles() throws IOException {
        Files.writeString(folder.resolve("export-stations.csv"), "old");

        service.export(range, folder);

        assertTrue(Files.readString(folder.resolve("export-stations.csv")).startsWith("station_id;"));
    }

    /**
     * Tests that a failure keeps the old files and leaves no temporary file (D4).
     */
    @Test
    void D4_failureKeepsTheOldFiles() throws IOException {
        Files.writeString(folder.resolve("export-route.csv"), "old");
        when(dao.findStops(range)).thenThrow(new DaoException("Error calling fn_get_export_stops", new SQLException()));

        assertThrows(DaoException.class, () -> service.export(range, folder));

        assertEquals("old", Files.readString(folder.resolve("export-route.csv")));
        assertEquals(1, filesIn(folder));
    }

    /** Number of files in the folder. */
    private static long filesIn(Path dir) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.count();
        }
    }
}