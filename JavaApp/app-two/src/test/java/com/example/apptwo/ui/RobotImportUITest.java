package com.example.apptwo.ui;

import com.example.apptwo.importer.RobotCsvReader;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;
import com.example.dao.RobotStationDao;
import com.example.domain.FleetRobot;
import com.example.station.RobotStation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RobotImportUITest {

    private static final String HEADER =
            "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id";

    @TempDir
    Path folder;

    // database in memory, one robot per id; fails with its own message for the ids in failMessages
    private static class MemoryRobotDao implements RobotDao {
        private final Map<String, FleetRobot> robots = new TreeMap<>();
        private final Map<String, String> failMessages;

        MemoryRobotDao() {
            this(Map.of());
        }

        MemoryRobotDao(Map<String, String> failMessages) {
            this.failMessages = failMessages;
        }

        @Override
        public boolean save(FleetRobot robot) {
            if (failMessages.containsKey(robot.id())) {
                throw new DaoException(failMessages.get(robot.id()), new RuntimeException());
            }
            return robots.put(robot.id(), robot) == null;
        }

        @Override
        public List<FleetRobot> findFleet() {
            List<FleetRobot> fleet = new ArrayList<>(robots.values());
            fleet.sort(Comparator.comparing(FleetRobot::refrigerated).thenComparing(FleetRobot::id));
            return fleet;
        }
    }

    // the stations S001 to S005 are registered
    private static class MemoryStationDao implements RobotStationDao {
        @Override
        public List<RobotStation> findAll() {
            return List.of(
                    new RobotStation("S001", "Entrada Norte", 10, null),
                    new RobotStation("S002", "Entrada Sul", 12, null),
                    new RobotStation("S003", "Praca Central", 10, null),
                    new RobotStation("S004", "Zona Restauracao", 12, null),
                    new RobotStation("S005", "Cinema", 12, null));
        }

        @Override
        public boolean save(String id, String name, int capacity, int areaId) {
            return true;
        }
    }

    private String run(MemoryRobotDao dao, String... lines) throws IOException {
        Path file = folder.resolve("robots.csv");
        Files.write(file, List.of(lines));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new RobotImportUI(new Scanner(file + "\n"), new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new RobotCsvReader(), dao, new MemoryStationDao()).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    // AC1: replaces USLP08, importing the file again updates the robots
    @Test
    void givenRobotsImportedBefore_whenImportingAgain_thenTheyAreUpdatedNotDuplicated() throws IOException {
        MemoryRobotDao dao = new MemoryRobotDao();
        dao.save(new FleetRobot("R0002", "ShopRobot 2", 25.0, 80.0, false, 10, "CHARGING"));

        run(dao, HEADER, "R0002,25.0,80.0,false,72,READY,S005");

        assertEquals(1, dao.findFleet().size());
        assertEquals(72, dao.findFleet().get(0).batteryLevel());
        assertEquals("S005", dao.findFleet().get(0).stationId());
    }

    // AC2 and AC3: the robot of the limits is saved in its registered station
    @Test
    void givenARobotWithARegisteredStation_whenImporting_thenItIsSavedInThatStation() throws IOException {
        MemoryRobotDao dao = new MemoryRobotDao();

        String output = run(dao, HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0001,60.0,220.0,false,95,READY,S004");

        assertEquals(1, dao.findFleet().size());
        assertEquals("S005", dao.findFleet().get(0).stationId());
        assertTrue(output.contains("Imported 1 robot(s); 1 ignored"));
    }

    // AC4: a station that is not registered
    @Test
    void givenARobotWithAnUnregisteredStation_whenImporting_thenItIsNotSavedAndShownAsAnErrorWithItsStation()
            throws IOException {
        MemoryRobotDao dao = new MemoryRobotDao();

        String output = run(dao, HEADER,
                "R0002,25.0,80.0,false,72,READY,S999",
                "R0003,25.0,80.0,false,50,READY,S001");

        assertEquals(List.of("R0003"), dao.findFleet().stream().map(FleetRobot::id).toList());
        assertTrue(output.contains("1 problem(s) found:"));
        assertTrue(output.contains("! R0002: station S999 is not registered."));
    }

    // AC4 and the forum (30/11): a full station refuses the robot, the rule comes from the database
    @Test
    void givenARobotWhoseStationIsFull_whenImporting_thenItIsNotSavedAndShownAsAnError() throws IOException {
        MemoryRobotDao dao = new MemoryRobotDao(Map.of("R0013", "The station S003 is full."));

        String output = run(dao, HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0013,25.0,80.0,false,78,READY,S003");

        assertEquals(1, dao.findFleet().size());
        assertTrue(output.contains("! R0013: The station S003 is full."));
    }

    // AC6
    @Test
    void givenMissingOrInvalidValues_whenImporting_thenEachErrorIsShownWithItsLine() throws IOException {
        String output = run(new MemoryRobotDao(), HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0003,abc,80.0,false,50,READY,S001",
                "R0004,25.0,80.0,false,50,READY,");

        assertTrue(output.contains("2 problem(s) found:"));
        assertTrue(output.contains("! Line 3: "));
        assertTrue(output.contains("! Line 4: "));
    }

    @Test
    void givenAMissingFile_whenImporting_thenAnErrorIsShown() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new RobotImportUI(new Scanner("nope.csv\n"), new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new RobotCsvReader(), new MemoryRobotDao(), new MemoryStationDao()).run();

        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("Error: could not read the file nope.csv."));
    }

    // AC7: by type and by station (forum: only the robots of this import)
    @Test
    void givenImportedRobots_whenTheImportEnds_thenTheyAreListedByTypeAndByStation() throws IOException {
        MemoryRobotDao dao = new MemoryRobotDao();
        dao.save(new FleetRobot("R0099", "ShopRobot 99", 25.0, 80.0, false, 90, "READY", "S001"));

        String output = run(dao, HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0003,25.0,80.0,false,50,READY,S001",
                "R0007,25.0,80.0,true,47,READY,S005");

        int regular = output.indexOf("Regular robots (2):");
        int refrigerated = output.indexOf("Refrigerated robots (1):");
        assertTrue(regular >= 0 && regular < refrigerated);
        // inside the regular robots: S001 comes before S005, each with its name
        int s001 = output.indexOf("Station S001 - Entrada Norte (1):", regular);
        int s005 = output.indexOf("Station S005 - Cinema (1):", regular);
        assertTrue(s001 > regular && s001 < s005 && s005 < refrigerated);
        assertTrue(output.indexOf("ShopRobot 3 (R0003)", s001) < s005);
        assertTrue(output.indexOf("ShopRobot 7 (R0007)", refrigerated) > refrigerated);
        assertTrue(output.indexOf("Station S005 - Cinema (1):", refrigerated) > refrigerated);
        assertFalse(output.contains("ShopRobot 99"));
    }

    // forum (03/11 and 30/11/2026): a robot that is not READY is imported in its station like the others
    @Test
    void givenRobotsThatAreNotReady_whenImporting_thenTheyAreSavedWithTheirState() throws IOException {
        MemoryRobotDao dao = new MemoryRobotDao();

        String output = run(dao, HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0007,25.0,80.0,true,47,CHARGING,S005");

        assertEquals(List.of("R0002", "R0007"), dao.findFleet().stream().map(FleetRobot::id).toList());
        assertTrue(output.contains("Imported 2 robot(s); 0 ignored (more than 30 kg or 80 l)."), output);
        assertTrue(output.contains("| CHARGING"), output);
        assertFalse(output.contains("not READY"), output);
    }
}
