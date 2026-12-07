package com.example.apptwo.importer;

import com.example.domain.FleetRobot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Reads robots.csv for the initial fleet, with the station of each robot (USLP15).
 *
 * <p>Only the robots within 30 kg and 80 l (USLP08) and in the state READY are imported (client, USLP12):
 * the others are counted or listed in the result, not imported.</p>
 */
public class RobotCsvReader {

    static final double MAX_WEIGHT = 30.0;
    static final double MAX_VOLUME = 80.0;
    private static final int FIELDS = 7;
    private static final Set<String> STATES = Set.of("READY", "BUSY", "CHARGING", "MAINTENANCE");
    static final String READY = "READY";

    /** Reads the file; invalid lines are reported and the other lines are still read. */
    public RobotImportResult read(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<FleetRobot> robots = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        List<String> notReady = new ArrayList<>();
        int ignored = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            int lineNumber = i + 1;
            if (line.isEmpty() || (i == 0 && line.startsWith("robot_id"))) {
                continue;
            }
            String[] fields = line.split(",", -1);
            if (fields.length != FIELDS) {
                errors.add("Line " + lineNumber + ": expected " + FIELDS + " fields, found " + fields.length + ".");
                continue;
            }
            try {
                FleetRobot robot = parse(fields);
                if (robot.maxWeight() > MAX_WEIGHT || robot.maxVolume() > MAX_VOLUME) {
                    ignored++;
                } else if (!READY.equals(robot.state())) {
                    notReady.add(robot.id() + " (" + robot.state() + ")");
                } else {
                    robots.add(robot);
                }
            } catch (IllegalArgumentException e) {
                errors.add("Line " + lineNumber + ": " + e.getMessage());
            }
        }
        return new RobotImportResult(robots, ignored, notReady, errors);
    }

    private static FleetRobot parse(String[] fields) {
        String id = fields[0].trim();
        if (!id.matches("R\\d+")) {
            throw new IllegalArgumentException("invalid robot id '" + id + "'.");
        }
        double maxWeight = positive(fields[1], "max_weight_kg");
        double maxVolume = positive(fields[2], "max_volume_l");

        String cooling = fields[3].trim().toLowerCase();
        if (!cooling.equals("true") && !cooling.equals("false")) {
            throw new IllegalArgumentException("has_cooling must be true or false, found '" + fields[3].trim() + "'.");
        }

        int battery;
        try {
            battery = Integer.parseInt(fields[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid battery_pct '" + fields[4].trim() + "'.");
        }
        if (battery < 0 || battery > 100) {
            throw new IllegalArgumentException("battery_pct must be between 0 and 100.");
        }

        String state = fields[5].trim().toUpperCase();
        if (!STATES.contains(state)) {
            throw new IllegalArgumentException("invalid status '" + fields[5].trim() + "'.");
        }

        String station = fields[6].trim();
        if (station.isEmpty()) {
            throw new IllegalArgumentException("station_id is required.");
        }
        return new FleetRobot(id, FleetRobot.nameFor(id), maxWeight, maxVolume,
                cooling.equals("true"), battery, state, station);
    }

    private static double positive(String value, String field) {
        double number;
        try {
            number = Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid " + field + " '" + value.trim() + "'.");
        }
        if (number <= 0) {
            throw new IllegalArgumentException(field + " must be positive.");
        }
        return number;
    }
}
