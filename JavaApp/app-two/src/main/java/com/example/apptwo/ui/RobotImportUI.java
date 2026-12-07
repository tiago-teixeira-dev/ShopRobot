package com.example.apptwo.ui;

import com.example.apptwo.importer.RobotCsvReader;
import com.example.apptwo.importer.RobotImportResult;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;
import com.example.dao.RobotStationDao;
import com.example.domain.FleetRobot;
import com.example.station.RobotStation;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Scanner;

/**
 * Back-office option that imports the robot fleet from robots.csv (USLP08).
 */
public class RobotImportUI {

    static final String DEFAULT_FILE = "data/robots.csv";

    private final Scanner in;
    private final PrintStream out;
    private final RobotCsvReader reader;
    private final RobotDao dao;
    private final RobotStationDao stationDao;

    public RobotImportUI(Scanner in, PrintStream out, RobotCsvReader reader, RobotDao dao,
                         RobotStationDao stationDao) {
        this.in = in;
        this.out = out;
        this.reader = reader;
        this.dao = dao;
        this.stationDao = stationDao;
    }

    /** Asks for the file, imports the robots and shows the errors and the fleet. */
    public void run() {
        out.print("Robots file [" + DEFAULT_FILE + "]: ");
        String typed = in.hasNextLine() ? in.nextLine().trim() : "";
        Path file = Path.of(typed.isEmpty() ? DEFAULT_FILE : typed);

        RobotImportResult result;
        try {
            result = reader.read(file);
        } catch (IOException e) {
            out.println("Error: could not read the file " + file + ".");
            return;
        }

        Map<String, String> stationNames;
        try {
            stationNames = stationDao.findAll().stream()
                    .collect(Collectors.toMap(RobotStation::id, RobotStation::name));
        } catch (DaoException e) {
            out.println("Error: could not read the stations from the database.");
            return;
        }

        List<String> errors = new ArrayList<>(result.errors());
        Set<String> importedIds = new HashSet<>();
        for (FleetRobot robot : result.robots()) {
            // USLP15: a robot is only imported into a registered station
            if (!stationNames.containsKey(robot.stationId())) {
                errors.add(robot.id() + ": station " + robot.stationId() + " is not registered.");
                continue;
            }
            try {
                dao.save(robot);
                importedIds.add(robot.id());
            } catch (DaoException e) {
                errors.add(robot.id() + ": " + e.getMessage());
            }
        }

        out.println();
        out.println("Imported " + importedIds.size() + " robot(s); " + result.ignored()
                + " ignored (more than 30 kg or 80 l).");
        // client (USLP12): only READY robots are imported
        if (!result.notReady().isEmpty()) {
            out.println(result.notReady().size() + " not imported because they are not READY: "
                    + String.join(", ", result.notReady()) + ".");
        }

        List<FleetRobot> fleet;
        try {
            fleet = dao.findFleet();
        } catch (DaoException e) {
            out.println("Error: could not read the fleet from the database.");
            fleet = List.of();
        }
        // only the robots of this import (forum, USLP15)
        fleet = fleet.stream().filter(robot -> importedIds.contains(robot.id())).toList();
        printGroup("Regular robots", fleet, false, stationNames);
        printGroup("Refrigerated robots", fleet, true, stationNames);

        if (!errors.isEmpty()) {
            out.println();
            out.println(errors.size() + " problem(s) found:");
            for (String error : errors) {
                out.println("  ! " + error);
            }
        }
    }

    /** Prints the robots of one type, grouped by station (USLP15 AC7). */
    private void printGroup(String title, List<FleetRobot> fleet, boolean refrigerated,
                            Map<String, String> stationNames) {
        List<FleetRobot> group = fleet.stream()
                .filter(robot -> robot.refrigerated() == refrigerated)
                .toList();
        out.println();
        out.println(title + " (" + group.size() + "):");
        Map<String, List<FleetRobot>> byStation = new TreeMap<>();
        for (FleetRobot robot : group) {
            byStation.computeIfAbsent(robot.stationId(), id -> new ArrayList<>()).add(robot);
        }
        byStation.forEach((stationId, robots) -> {
            out.println("  Station " + stationId + " - " + stationNames.get(stationId) + " (" + robots.size() + "):");
            for (FleetRobot robot : robots) {
                out.printf("    - %s (%s) | max %.1f kg, %.1f l | battery %d%% | %s%n",
                        robot.name(), robot.id(), robot.maxWeight(), robot.maxVolume(),
                        robot.batteryLevel(), robot.state());
            }
        });
    }
}
