package com.example.importer;

import com.example.domain.SystemData;
import com.example.domain.Station;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class CsvImporterTest {

    private SystemData systemData;

    @BeforeEach
    public void setUp() {
        systemData = new SystemData();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /** Adds a station directly to systemData so robot tests can reference it. */
    private void addStation(String id, int capacity) {
        systemData.getStations().put(id, new Station(id, "Station " + id, capacity, 0.0, 0.0));
    }

    private File writeTempCsv(String prefix, String content) throws IOException {
        File f = File.createTempFile(prefix, ".csv");
        f.deleteOnExit();
        try (FileWriter w = new FileWriter(f)) {
            w.write(content);
        }
        return f;
    }

    // -----------------------------------------------------------------------
    // Extension validation
    // -----------------------------------------------------------------------

    @Test
    public void testInvalidExtensionRobots() {
        // A .txt file must be rejected without loading anything
        CsvImporter.loadRobots("robots.txt", systemData);
        assertTrue(systemData.getRobots().isEmpty());
    }

    @Test
    public void testInvalidExtensionStations() {
        CsvImporter.loadStations("stations.json", systemData);
        assertTrue(systemData.getStations().isEmpty());
    }

    @Test
    public void testInvalidExtensionOrders() {
        CsvImporter.loadOrders("orders.xlsx", systemData);
        assertTrue(systemData.getOrders().isEmpty());
    }

    // -----------------------------------------------------------------------
    // Happy path
    // -----------------------------------------------------------------------

    @Test
    public void testValidRobotImport() throws IOException {
        addStation("S004", 10);
        File f = writeTempCsv("valid_robots",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "R0001,60.0,220.0,false,95,READY,S004\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertEquals(1, systemData.getRobots().size());
        assertTrue(systemData.getRobots().containsKey("R0001"));
        assertEquals(95, systemData.getRobots().get("R0001").getBatteryPct());
    }

    @Test
    public void testValidStationImport() throws IOException {
        File f = writeTempCsv("valid_stations",
                "station_id,name,max_capacity,pos_x,pos_y\n" +
                "S001,Main Station,5,10.0,20.0\n");

        CsvImporter.loadStations(f.getAbsolutePath(), systemData);

        assertEquals(1, systemData.getStations().size());
        assertEquals(5, systemData.getStations().get("S001").getMaxCapacity());
    }

    // -----------------------------------------------------------------------
    // Abort on malformed line
    // -----------------------------------------------------------------------

    @Test
    public void testMalformedRobotImportAbortsAll() throws IOException {
        addStation("S004", 10);
        // R0001 has "cem" instead of a number → parse error → abort → R0002 must NOT be loaded
        File f = writeTempCsv("malformed_robots",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "R0001,60.0,220.0,false,cem,READY,S004\n" +
                "R0002,60.0,220.0,false,100,READY,S004\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertTrue(systemData.getRobots().isEmpty(),
                "Import must be fully cancelled when any line is malformed");
    }

    @Test
    public void testMissingFile() {
        CsvImporter.loadOrders("ficheiro_inexistente.csv", systemData);
        assertTrue(systemData.getOrders().isEmpty());
    }

    // -----------------------------------------------------------------------
    // Station capacity – happy paths
    // -----------------------------------------------------------------------

    @Test
    public void testBusyRobotsDoNotConsumeCapacity() throws IOException {
        // Station capacity = 1, but 1 BUSY + 1 READY → only READY counts → OK
        addStation("S001", 1);
        File f = writeTempCsv("busy_robots",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "B001,50.0,100.0,false,80,BUSY,S001\n" +
                "R001,50.0,100.0,false,90,READY,S001\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertEquals(2, systemData.getRobots().size(), "Both BUSY and READY must be loaded when parked count = capacity");
    }

    @Test
    public void testExactlyAtCapacityIsAccepted() throws IOException {
        // capacity=2, 2 READY → exactly at limit → accepted
        addStation("S002", 2);
        File f = writeTempCsv("exact_capacity",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "R001,50.0,100.0,false,90,READY,S002\n" +
                "R002,50.0,100.0,false,85,READY,S002\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertEquals(2, systemData.getRobots().size());
    }

    @Test
    public void testExampleFromSpec() throws IOException {
        // Spec example: capacity=10, 9 parked + 2 BUSY = 11 robots → all accepted
        addStation("S010", 10);
        StringBuilder csv = new StringBuilder(
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n");
        for (int i = 1; i <= 9; i++) {
            csv.append("R00").append(i).append(",50.0,100.0,false,80,READY,S010\n");
        }
        csv.append("B001,50.0,100.0,false,50,BUSY,S010\n");
        csv.append("B002,50.0,100.0,false,50,BUSY,S010\n");

        File f = writeTempCsv("spec_example", csv.toString());
        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertEquals(11, systemData.getRobots().size(),
                "11 robots (9 parked + 2 BUSY) must all load when capacity=10");
    }

    // -----------------------------------------------------------------------
    // Station capacity – rejection / abort cases
    // -----------------------------------------------------------------------

    @Test
    public void testCapacityExceededAbortsImport() throws IOException {
        // capacity=1, 2 READY → second robot exceeds limit → full abort
        addStation("S003", 1);
        File f = writeTempCsv("over_capacity",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "R001,50.0,100.0,false,90,READY,S003\n" +
                "R002,50.0,100.0,false,85,READY,S003\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertTrue(systemData.getRobots().isEmpty(),
                "Import must be fully cancelled when station capacity is exceeded");
    }

    @Test
    public void testUnknownStationAbortsImport() throws IOException {
        // S_UNKNOWN is not in systemData → abort
        File f = writeTempCsv("unknown_station",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "R001,50.0,100.0,false,90,READY,S_UNKNOWN\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertTrue(systemData.getRobots().isEmpty(),
                "Import must be aborted when the referenced station does not exist");
    }

    @Test
    public void testBusyRobotWithUnknownStationIsAllowed() throws IOException {
        // BUSY robots don't validate capacity/station existence → must be accepted even if station missing
        File f = writeTempCsv("busy_unknown_station",
                "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n" +
                "B001,50.0,100.0,false,50,BUSY,S_UNKNOWN\n");

        CsvImporter.loadRobots(f.getAbsolutePath(), systemData);

        assertEquals(1, systemData.getRobots().size(),
                "BUSY robots must be accepted even when their station is not loaded");
    }
}