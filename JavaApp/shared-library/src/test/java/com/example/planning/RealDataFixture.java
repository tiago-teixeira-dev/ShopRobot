package com.example.planning;

import com.example.domain.SystemData;
import com.example.importer.CsvImporter;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads the real data in {@code JavaApp/data} with the USEI01 importer, for the USEI05 tests that
 * check the expected numbers of the provided dataset.
 */
final class RealDataFixture {

    private RealDataFixture() {
    }

    /**
     * Loads the stations, robots and orders of {@code JavaApp/data}. Maven runs the tests from
     * {@code JavaApp/shared-library}; an IDE may run them from {@code JavaApp}, so both are tried.
     *
     * @return the loaded data
     * @throws IllegalStateException if the data folder is not found
     */
    static SystemData load() {
        Path folder = null;
        for (Path candidate : new Path[]{Path.of("..", "data"), Path.of("data")}) {
            if (Files.isRegularFile(candidate.resolve("robots.csv"))) {
                folder = candidate;
                break;
            }
        }
        if (folder == null) {
            throw new IllegalStateException("Real data not found: run the tests from JavaApp or JavaApp/shared-library.");
        }
        SystemData data = new SystemData();
        CsvImporter.loadStations(folder.resolve("stations.csv").toString(), data);
        CsvImporter.loadRobots(folder.resolve("robots.csv").toString(), data);
        CsvImporter.loadOrders(folder.resolve("orders.csv").toString(), data);
        return data;
    }
}
