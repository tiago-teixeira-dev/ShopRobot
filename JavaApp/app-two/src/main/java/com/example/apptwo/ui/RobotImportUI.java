package com.example.apptwo.ui;

import com.example.apptwo.importer.RobotCsvReader;
import com.example.apptwo.importer.RobotImportResult;
import com.example.dao.DaoException;
import com.example.dao.RobotDao;
import com.example.domain.FleetRobot;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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

    public RobotImportUI(Scanner in, PrintStream out, RobotCsvReader reader, RobotDao dao) {
        this.in = in;
        this.out = out;
        this.reader = reader;
        this.dao = dao;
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

        List<String> errors = new ArrayList<>(result.errors());
        int saved = 0;
        for (FleetRobot robot : result.robots()) {
            try {
                dao.save(robot);
                saved++;
            } catch (DaoException e) {
                errors.add(robot.id() + ": " + e.getMessage());
            }
        }

        out.println();
        out.println("Imported " + saved + " robot(s); " + result.ignored()
                + " ignored (more than 30 kg or 80 l).");

        List<FleetRobot> fleet;
        try {
            fleet = dao.findFleet();
        } catch (DaoException e) {
            out.println("Error: could not read the fleet from the database.");
            fleet = List.of();
        }
        printGroup("Regular robots", fleet, false);
        printGroup("Refrigerated robots", fleet, true);

        if (!errors.isEmpty()) {
            out.println();
            out.println(errors.size() + " problem(s) found:");
            for (String error : errors) {
                out.println("  ! " + error);
            }
        }
    }

    private void printGroup(String title, List<FleetRobot> fleet, boolean refrigerated) {
        List<FleetRobot> group = fleet.stream()
                .filter(robot -> robot.refrigerated() == refrigerated)
                .toList();
        out.println();
        out.println(title + " (" + group.size() + "):");
        for (FleetRobot robot : group) {
            out.printf("  - %s (%s) | max %.1f kg, %.1f l | battery %d%% | %s%n",
                    robot.name(), robot.id(), robot.maxWeight(), robot.maxVolume(),
                    robot.batteryLevel(), robot.state());
        }
    }
}
