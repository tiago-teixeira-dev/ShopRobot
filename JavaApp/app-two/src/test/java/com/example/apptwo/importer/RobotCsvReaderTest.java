package com.example.apptwo.importer;

import com.example.domain.FleetRobot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RobotCsvReaderTest {

    private static final String HEADER =
            "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id";

    @TempDir
    Path folder;

    private RobotImportResult read(String... lines) throws IOException {
        Path file = folder.resolve("robots.csv");
        Files.write(file, List.of(lines));
        return new RobotCsvReader().read(file);
    }

    @Test
    void ac1KeepsOnlyTheRobotsWithin30KgAnd80Litres() throws IOException {
        RobotImportResult result = read(HEADER,
                "R0001,60.0,220.0,false,95,READY,S004",
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0003,30.0,81.0,false,50,READY,S001");

        assertEquals(1, result.robots().size());
        assertEquals("R0002", result.robots().get(0).id());
        assertEquals(2, result.ignored());
    }

    // USLP15 AC3: the station of the file is kept (it replaces "ac2ImportsTheRobotWhateverItsStation" of USLP08)
    @Test
    void givenARobotWithAStation_whenReading_thenTheStationIsKept() throws IOException {
        RobotImportResult result = read(HEADER, "R0002,25.0,80.0,false,72,READY, S005 ");

        assertEquals("S005", result.robots().get(0).stationId());
    }

    // USLP15 AC6: the station is now required (it replaces the empty station accepted by USLP08)
    @Test
    void givenARobotWithoutStation_whenReading_thenTheLineIsAnError() throws IOException {
        RobotImportResult result = read(HEADER,
                "R0007,25.0,80.0,true,47,CHARGING,",
                "R0002,25.0,80.0,false,72,READY,S005");

        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).startsWith("Line 2: "));
        assertTrue(result.errors().get(0).contains("station_id"));
        assertEquals(1, result.robots().size());
    }

    @Test
    void ac3BuildsTheNameFromTheIdWithoutTheLeadingZeros() throws IOException {
        RobotImportResult result = read(HEADER, "R0010,25.0,80.0,true,44,READY,S001");

        FleetRobot robot = result.robots().get(0);
        assertEquals("ShopRobot 10", robot.name());
        assertTrue(robot.refrigerated());
    }

    @Test
    void givenRobotIdR0002_whenReading_thenTheNameIsShopRobot2() throws IOException {
        RobotImportResult result = read(HEADER, "R0002,25.0,80.0,false,72,READY,S005");

        assertEquals("ShopRobot 2", result.robots().get(0).name());
    }

    @Test
    void ac4ReportsEachInvalidLineAndKeepsReadingTheOthers() throws IOException {
        RobotImportResult result = read(HEADER,
                "R0003,abc,80.0,false,50,READY,S001",
                "R0004,20.0,70.0,true,50,READY",
                "R0005,20.0,70.0,maybe,50,READY,S001",
                "R0006,20.0,70.0,false,50,LOST,S001",
                "R0008,20.0,70.0,false,50,READY,S001");

        assertEquals(4, result.errors().size());
        assertTrue(result.errors().get(0).startsWith("Line 2: "));
        assertTrue(result.errors().get(1).startsWith("Line 3: "));
        assertEquals(1, result.robots().size());
        assertEquals("R0008", result.robots().get(0).id());
    }

    // client (USLP12): only the READY robots are imported; the others are listed with their state
    @Test
    void givenRobotsThatAreNotReady_whenReading_thenOnlyTheReadyOnesAreImported() throws IOException {
        RobotImportResult result = read(HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0007,25.0,80.0,true,47,CHARGING,S005",
                "R0010,25.0,80.0,true,44,BUSY,S001",
                "R0014,25.0,80.0,false,45,MAINTENANCE,S005",
                "R0001,60.0,220.0,false,95,BUSY,S004");

        assertEquals(List.of("R0002"), result.robots().stream().map(FleetRobot::id).toList());
        assertEquals(List.of("R0007 (CHARGING)", "R0010 (BUSY)", "R0014 (MAINTENANCE)"), result.notReady());
        assertEquals(1, result.ignored());
        assertTrue(result.errors().isEmpty());
    }
}
