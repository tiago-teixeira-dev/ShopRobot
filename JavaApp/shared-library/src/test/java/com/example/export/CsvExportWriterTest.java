package com.example.export;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests of {@link CsvExportWriter} (USLP18): each file follows the CSV contract of the readme.
 */
class CsvExportWriterTest {

    private final CsvExportWriter writer = new CsvExportWriter();
    private final Locale original = Locale.getDefault();

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 5, 13, 41);
    private static final LocalDateTime DELIVERY = LocalDateTime.of(2026, 12, 5, 15, 0);

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(original);
    }

    /**
     * Tests the header and one row of export-orders-robot.csv (AC4).
     */
    @Test
    void AC4_ordersHeaderAndRows() throws IOException {
        StringWriter out = new StringWriter();

        writer.writeOrders(List.of(
                new ExportSubOrder("O0012", 31, START, DELIVERY, "R0002", "Ana Silva", "ana.silva@mail.com")), out);

        assertEquals("order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email\n"
                        + "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;ana.silva@mail.com\n",
                out.toString());
    }

    /**
     * Tests the route file: stops in order, level change as two elevator rows, delivery last (AC5).
     */
    @Test
    void AC5_routeWithElevatorsAndDeliveryLast() throws IOException {
        StringWriter out = new StringWriter();

        writer.writeRoute(List.of(
                new ExportStop("O0012", 31, 1, "shop", "Continente", 0, -8.6551234, 41.1810123,
                        LocalDateTime.of(2026, 12, 5, 13, 52)),
                new ExportStop("O0012", 31, 2, "elevator", "elevator -2", 0, -8.6547, 41.1812,
                        LocalDateTime.of(2026, 12, 5, 14, 9)),
                new ExportStop("O0012", 31, 3, "elevator", "elevator -2", 1, -8.6547, 41.1812,
                        LocalDateTime.of(2026, 12, 5, 14, 14)),
                new ExportStop("O0012", 31, 4, "com/example/delivery", "FNAC", 0, -8.6548434, 41.181305, DELIVERY)), out);

        assertEquals("order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time\n"
                        + "O0012;31;1;shop;Continente;0;-8.65512340;41.18101230;2026-12-05 13:52\n"
                        + "O0012;31;2;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:09\n"
                        + "O0012;31;3;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:14\n"
                        + "O0012;31;4;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n",
                out.toString());
    }

    /**
     * Tests the robots file, with a robot in a station and a refrigerated one (AC6).
     */
    @Test
    void AC6_robotsColumns() throws IOException {
        StringWriter out = new StringWriter();

        writer.writeRobots(List.of(
                new ExportRobot("R0002", 87, "READY", "S001", 0.0, -8.656, 41.18, 25, 80, false),
                new ExportRobot("R0005", 64.5, "READY", "S002", 1.0, -8.653, 41.182, 25, 80, true)), out);

        assertEquals("robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\n"
                        + "R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;0\n"
                        + "R0005;64.50;READY;S002;1;-8.65300000;41.18200000;25.00;80.00;1\n",
                out.toString());
    }

    /**
     * Tests that a robot out of a station has empty station, level and point (AC6, A3).
     */
    @Test
    void AC6_robotWithoutStationHasEmptyValues() throws IOException {
        StringWriter out = new StringWriter();

        writer.writeRobots(List.of(
                new ExportRobot("R0003", 54.5, "BUSY", null, null, null, null, 20, 60, false)), out);

        assertEquals("robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\n"
                        + "R0003;54.50;BUSY;;;;;20.00;60.00;0\n",
                out.toString());
    }

    /**
     * Tests the stations file (AC7).
     */
    @Test
    void AC7_stationsColumns() throws IOException {
        StringWriter out = new StringWriter();

        writer.writeStations(List.of(
                new ExportStation("S001", "Station North", 0, -8.656, 41.18, 10)), out);

        assertEquals("station_id;name;level;longitude;latitude;max_capacity\n"
                        + "S001;Station North;0;-8.65600000;41.18000000;10\n",
                out.toString());
    }

    /**
     * Tests that an empty list writes only the header.
     */
    @Test
    void emptyListWritesOnlyTheHeader() throws IOException {
        StringWriter out = new StringWriter();

        writer.writeStations(List.of(), out);

        assertEquals("station_id;name;level;longitude;latitude;max_capacity\n", out.toString());
    }

    /**
     * Tests that a half level keeps its decimals and a negative level has its sign.
     */
    @Test
    void levelWithoutUselessZeros() {
        assertEquals("0", CsvExportWriter.levelText(0.0));
        assertEquals("0.5", CsvExportWriter.levelText(0.5));
        assertEquals("-1", CsvExportWriter.levelText(-1.0));
    }

    /**
     * Tests that ';' and line breaks are removed from the names (contract).
     */
    @Test
    void textIsCleaned() {
        assertEquals("Shop A  B C", CsvExportWriter.clean("Shop A; B\nC"));
        assertEquals("", CsvExportWriter.clean(null));
    }

    /**
     * Tests that the numbers use a dot even when the computer is in Portuguese.
     */
    @Test
    void dotInAnyLocale() throws IOException {
        Locale.setDefault(new Locale("pt", "PT"));
        StringWriter out = new StringWriter();

        writer.writeStations(List.of(
                new ExportStation("S001", "Station North", 0, -8.656, 41.18, 10)), out);

        assertEquals("station_id;name;level;longitude;latitude;max_capacity\n"
                        + "S001;Station North;0;-8.65600000;41.18000000;10\n",
                out.toString());
    }
}