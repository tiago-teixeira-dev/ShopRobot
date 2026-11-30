package com.example.export;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Writes the four export files of USLP18 following the CSV contract of the readme:
 * separator ';', header on the first line, lines ending with '\n', decimals with '.',
 * coordinates with 8 decimals (longitude first), times as YYYY-MM-DD HH:MM, booleans 0/1,
 * empty value for a missing value.
 */
public class CsvExportWriter {

    static final String SEP = ";";
    static final String NL = "\n";

    static final String ORDERS_HEADER =
            "order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email";
    static final String ROUTE_HEADER =
            "order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time";
    static final String ROBOTS_HEADER =
            "robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling";
    static final String STATIONS_HEADER =
            "station_id;name;level;longitude;latitude;max_capacity";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Writes export-orders-robot.csv (AC4).
     *
     * @param rows sub-orders to write
     * @param out  where the text is written
     * @throws IOException if the text cannot be written
     */
    public void writeOrders(List<ExportSubOrder> rows, Writer out) throws IOException {
        out.write(ORDERS_HEADER + NL);

        for(ExportSubOrder row : rows) {
            out.write(row.orderId() + SEP
                    + row.subOrderId() + SEP
                    + time(row.startTime()) + SEP
                    + time(row.deliveryTime()) + SEP
                    + row.robotId() + SEP
                    + clean(row.customerName()) + SEP
                    + clean(row.customerEmail()) + NL);
        }
    }

    /**
     * Writes export-route.csv (AC5). The rows must already be ordered (delivery last).
     *
     * @param rows stops to write
     * @param out  where the text is written
     * @throws IOException if the text cannot be written
     */
    public void writeRoute(List<ExportStop> rows, Writer out) throws IOException {
        out.write(ROUTE_HEADER + NL);

        for(ExportStop stop : rows) {
            out.write(stop.orderId() + SEP
                    + stop.subOrderId() + SEP + stop.stopOrder() + SEP
                    + stop.locationType() + SEP + clean(stop.locationName()) + SEP
                    + levelText(stop.level()) + SEP + coordinate(stop.longitude()) + SEP
                    + coordinate(stop.latitude()) + SEP
                    + time(stop.expectedTime()) + NL);
        }
    }

    /**
     * Writes export-robots.csv (AC6). A robot without station has empty station, level and point.
     *
     * @param rows robots to write
     * @param out  where the text is written
     * @throws IOException if the text cannot be written
     */
    public void writeRobots(List<ExportRobot> rows, Writer out) throws IOException {
        out.write(ROBOTS_HEADER + NL);

        for(ExportRobot robot: rows) {
            out.write(robot.robotId() + SEP
                    + twoDecimals(robot.battery()) + SEP
                    + robot.status() + SEP
                    + (robot.stationId() == null ? "" : robot.stationId()) + SEP
                    + (robot.level() == null ? "" : levelText(robot.level())) + SEP
                    + (robot.longitude() == null ? "" : coordinate(robot.longitude())) + SEP
                    + (robot.latitude() == null ? "" : coordinate(robot.latitude())) + SEP
                    + twoDecimals(robot.maxWeight()) + SEP
                    + twoDecimals(robot.maxVolume()) + SEP
                    + (robot.cooling() ? "1" : "0") + NL);
        }
    }

    /**
     * Writes export-stations.csv (AC7).
     *
     * @param rows stations to write
     * @param out  where the text is written
     * @throws IOException if the text cannot be written
     */
    public void writeStations(List<ExportStation> rows, Writer out) throws IOException {
        out.write(STATIONS_HEADER + NL);

        for(ExportStation station: rows) {
            out.write(station.stationId() + SEP
                    + clean(station.name()) + SEP
                    + levelText(station.level()) + SEP
                    + coordinate(station.longitude()) + SEP
                    + coordinate(station.latitude()) + SEP
                    + station.maxCapacity() + NL);
        }
    }

    /**
     * Level without useless zeros: 0.0 -> "0", 0.5 -> "0.5", -1.0 -> "-1".
     */
    static String levelText(double level) {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }

    /**
     * Text without ';' and line breaks (each one becomes a space); null becomes "".
     */
    static String clean(String text) {
        if(text == null) {
            return "";
        }

        return text.replace(";", " ").replace("\r", " ").replace("\n", " ");
    }

    /** Coordinate with 8 decimals and a dot. */
    private static String coordinate(double value) {
        return String.format(Locale.ROOT, "%.8f", value);
    }

    /** Number with 2 decimals and a dot. */
    private static String twoDecimals(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** Time as YYYY-MM-DD HH:MM. */
    private static String time(LocalDateTime value) {
        return value.format(TIME);
    }
}