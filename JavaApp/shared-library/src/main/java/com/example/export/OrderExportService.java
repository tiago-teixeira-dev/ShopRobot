package com.example.export;

import com.example.dao.DaoException;
import com.example.dao.OrderExportDao;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the processed orders of a range and exports them to the four CSV files (USLP18).
 *
 * <p>All the data is read first; then the four files are written as {@code .tmp} and renamed only
 * when the four are complete, so the ARQCP applications never read a mix of two exports (D4).</p>
 */
public class OrderExportService {

    static final String ORDERS_FILE = "export-orders-robot.csv";
    static final String ROUTE_FILE = "export-route.csv";
    static final String ROBOTS_FILE = "export-robots.csv";
    static final String STATIONS_FILE = "export-stations.csv";

    /** Message used when the range has no processed order. */
    static final String NO_ORDERS = "No processed orders in this range.";

    /** Writes the content of one file. */
    @FunctionalInterface
    private interface FileContent {
        void writeTo(Writer out) throws IOException;
    }

    private final OrderExportDao dao;
    private final CsvExportWriter writer;

    /**
     * Creates the service.
     *
     * @param dao    where the data of the export is read
     * @param writer writes the CSV text
     */
    public OrderExportService(OrderExportDao dao, CsvExportWriter writer) {
        this.dao = dao;
        this.writer = writer;
    }

    /**
     * Processed orders of the range; nothing is written (AC1, AC2).
     *
     * @param range range of delivery dates
     * @return the orders, ordered by delivery time
     * @throws DaoException if they cannot be read
     */
    public List<ExportOrder> find(ExportRange range) {
        return dao.findOrders(range);
    }

    /**
     * Writes the four files in the folder, all or nothing (AC3 to AC7, D4).
     *
     * @param range  range of delivery dates
     * @param folder folder of the files; created if missing
     * @return the four files written
     * @throws IllegalArgumentException if the range has no processed order
     * @throws IllegalStateException    if the files cannot be written; the old files stay
     * @throws DaoException             if the data cannot be read; no file is changed
     */
    public List<Path> export(ExportRange range, Path folder) {
        List<ExportSubOrder> subOrders = dao.findSubOrders(range);
        List<ExportStop> stops = dao.findStops(range);
        List<ExportRobot> robots = dao.findRobots(range);
        List<ExportStation> stations = dao.findStations(range);

        if(subOrders.isEmpty()) {
            throw new IllegalArgumentException(NO_ORDERS);
        }

        List<Path> temporary = new ArrayList<>();
        try {
            Files.createDirectories(folder);
            temporary.add(writeTemporary(folder, ORDERS_FILE, out -> writer.writeOrders(subOrders, out)));
            temporary.add(writeTemporary(folder, ROUTE_FILE, out -> writer.writeRoute(stops, out)));
            temporary.add(writeTemporary(folder, ROBOTS_FILE, out -> writer.writeRobots(robots, out)));
            temporary.add(writeTemporary(folder, STATIONS_FILE, out -> writer.writeStations(stations, out)));

            List<Path> written = new ArrayList<>();
            for (Path tmp : temporary) {
                written.add(moveIntoPlace(tmp));
            }
            return written;
        } catch (IOException e) {
            deleteQuietly(temporary);
            throw new IllegalStateException("Could not write the files: " + e.getMessage(), e);
        }
    }

    /**
     * Writes one file as name.tmp in the folder.
     *
     * @return the path of the .tmp file
     */
    private static Path writeTemporary(Path folder, String name, FileContent content) throws IOException {
        Path tmp = folder.resolve(name + ".tmp");
        try (Writer out = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            content.writeTo(out);
        }
        return tmp;
    }

    /**
     * Renames name.tmp to name, replacing the file of a previous export.
     *
     * @return the final path
     */
    private static Path moveIntoPlace(Path tmp) throws IOException {
        String name = tmp.getFileName().toString().replace(".tmp", "");
        Path target = tmp.resolveSibling(name);
        return Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Deletes the .tmp files after a failure, ignoring errors. */
    private static void deleteQuietly(List<Path> files) {
        for (Path file : files) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // nothing else to do
            }
        }
    }
}