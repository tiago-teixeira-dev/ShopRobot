package com.example.apptwo.ui;

import com.example.apptwo.importer.RobotCsvReader;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;
import com.example.domain.FleetRobot;
import org.junit.jupiter.api.Disabled;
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
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("USLP08 in progress: enabled with the back-office option (#133)")
class RobotImportUITest {

    private static final String HEADER =
            "robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id";

    @TempDir
    Path folder;

    // database in memory; fails for the ids in failIds
    private static class MemoryRobotDao implements RobotDao {
        private final List<FleetRobot> robots = new ArrayList<>();
        private final List<String> failIds;

        MemoryRobotDao(String... failIds) {
            this.failIds = List.of(failIds);
        }

        @Override
        public boolean save(FleetRobot robot) {
            if (failIds.contains(robot.id())) {
                throw new DaoException("Error calling fn_import_robot", new RuntimeException());
            }
            robots.add(robot);
            return true;
        }

        @Override
        public List<FleetRobot> findFleet() {
            List<FleetRobot> fleet = new ArrayList<>(robots);
            fleet.sort(Comparator.comparing(FleetRobot::refrigerated).thenComparing(FleetRobot::id));
            return fleet;
        }
    }

    private String run(MemoryRobotDao dao, String... lines) throws IOException {
        Path file = folder.resolve("robots.csv");
        Files.write(file, List.of(lines));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new RobotImportUI(new Scanner(file + "\n"), new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new RobotCsvReader(), dao).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void ac5ListsTheImportedRobotsSplitIntoRegularAndRefrigerated() throws IOException {
        String output = run(new MemoryRobotDao(), HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0007,25.0,80.0,true,47,CHARGING,S005",
                "R0001,60.0,220.0,false,95,READY,S004");

        assertTrue(output.contains("Imported 2 robot(s); 1 ignored"));
        assertTrue(output.contains("Regular robots (1):"));
        assertTrue(output.contains("ShopRobot 2 (R0002)"));
        assertTrue(output.contains("Refrigerated robots (1):"));
        assertTrue(output.contains("ShopRobot 7 (R0007)"));
        assertTrue(output.indexOf("ShopRobot 2") < output.indexOf("Refrigerated robots"));
    }

    @Test
    void ac4ShowsTheErrorsOfTheFileAndOfTheDatabase() throws IOException {
        String output = run(new MemoryRobotDao("R0013"), HEADER,
                "R0002,25.0,80.0,false,72,READY,S005",
                "R0003,abc,80.0,false,50,READY,S001",
                "R0013,25.0,80.0,false,78,READY,S003");

        assertTrue(output.contains("2 problem(s) found:"));
        assertTrue(output.contains("! Line 3: "));
        assertTrue(output.contains("! R0013: "));
    }

    @Test
    void ac4ShowsAnErrorWhenTheFileDoesNotExist() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new RobotImportUI(new Scanner("nope.csv\n"), new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new RobotCsvReader(), new MemoryRobotDao()).run();

        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("Error: could not read the file nope.csv."));
    }
}
