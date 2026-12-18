package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.domain.MallPlaceOption;
import com.example.mallmap.MallPlaceReader;
import com.example.station.RobotStation;
import com.example.station.RobotStationService;
import com.example.station.StationRegistration;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Back-office option that registers a robot station of the mall (USLP14, option 16): ID (the next free
 * one is suggested), location chosen by level and place as the delivery spot of USLP13, name (the
 * complete name "&lt;name&gt;, near &lt;place&gt;" is suggested, forum 03/12) and capacity. An ID that
 * already exists updates that station (forum, 24/11).
 *
 * <p>It only reads, calls {@link RobotStationService} and prints: the rules are in the service. A value
 * that is not valid stops the registration with its message, and nothing is saved.</p>
 */
public class RobotStationUI {

    static final String NOT_REGISTERED = "Station not registered.";
    static final String INVALID_LEVEL = "Invalid level.";
    static final String INVALID_CHOICE = "Invalid choice.";
    static final String PARKING_NOT_CONFIRMED = "Not confirmed on the parking level.";

    private final Scanner in;
    private final PrintStream out;
    private final RobotStationService service;

    /**
     * Creates the option.
     *
     * @param in      where the answers are read from (the menu's Scanner)
     * @param out     where the messages are written to
     * @param service the rules and the data of the stations
     */
    public RobotStationUI(Scanner in, PrintStream out, RobotStationService service) {
        this.in = in;
        this.out = out;
        this.service = service;
    }

    /** Shows the stations, asks for the data of the station and registers it. */
    public void run() {
        try {
            showStations();
            register();
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            out.println(NOT_REGISTERED);
        } catch (DaoException e) {
            out.println("Error: " + e.getMessage());
            out.println(NOT_REGISTERED);
        }
    }

    /** Lists the stations that exist, with their place. */
    private void showStations() {
        List<RobotStation> stations = service.stations();
        out.println("Robot stations:");
        if (stations.isEmpty()) {
            out.println("  (none)");
        }
        for (RobotStation station : stations) {
            out.println("  " + station.describe());
        }
    }

    /** Asks for the ID, the location, the name and the capacity, and saves the station. */
    private void register() {
        String suggested = service.suggestId();
        out.print("Station ID [" + suggested + "]: ");
        String typed = readLine();
        String id = service.checkId(typed.isEmpty() ? suggested : typed);

        Optional<RobotStation> existing = service.find(id);
        existing.ifPresent(station ->
                out.println("Station " + id + " exists (" + station.describe() + "): its data will be updated."));

        MallPlaceOption place = choosePlace(id);
        String name = chooseName(id, place);

        out.print("Capacity (even number from " + RobotStationService.MIN_CAPACITY + " to "
                + RobotStationService.MAX_CAPACITY + "): ");
        int capacity = readCapacity();

        StationRegistration result = service.register(id, name, capacity, place);
        for (String warning : result.warnings()) {
            out.println("Warning: " + warning);
        }
        out.println("Station " + id + (result.created() ? " registered: " : " updated: ")
                + result.station().describe());
    }

    /**
     * The location as in USLP13 (AC3): first the level, then a place of that level. After the level, the
     * stations already on it are shown as a warning, and a customers' parking level must be confirmed
     * (forum 11/12).
     *
     * @param id the ID of the station being registered
     * @return the chosen place
     * @throws IllegalArgumentException if the level or the place is not valid, or a parking level is not
     *                                  confirmed
     */
    private MallPlaceOption choosePlace(String id) {
        List<Double> levels = service.levels();
        List<String> names = new ArrayList<>();
        for (double level : levels) {
            names.add(MallPlaceReader.levelText(level));
        }
        out.println("Levels: " + String.join(", ", names));
        out.print("Level: ");
        double level = readLevel(levels);
        warnStationsOn(level, id);

        List<MallPlaceOption> places = service.placesOf(level);
        if (places.isEmpty()) {
            throw new IllegalArgumentException("No places on level " + MallPlaceReader.levelText(level) + ".");
        }
        if (service.isParkingLevel(places)) {
            confirmParkingLevel(level);
        }
        for (int i = 0; i < places.size(); i++) {
            out.println((i + 1) + " - " + places.get(i).label());
        }
        out.print("Place: ");
        try {
            int choice = Integer.parseInt(readLine());
            if (choice < 1 || choice > places.size()) {
                throw new IllegalArgumentException(INVALID_CHOICE);
            }
            return places.get(choice - 1);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(INVALID_CHOICE);
        }
    }

    /**
     * A customers' parking level is not a usual place for a station (forum 11/12): the administrator is
     * warned and must confirm with "y" (or "yes"); any other answer cancels the registration.
     *
     * @param level the parking level chosen
     * @throws IllegalArgumentException if the administrator does not confirm
     */
    private void confirmParkingLevel(double level) {
        out.println("Warning: level " + MallPlaceReader.levelText(level)
                + " is a customers' parking level, which is not a usual location for a robot station.");
        out.print("Register the station on this level? (y/n): ");
        String answer = readLine().toLowerCase();
        if (!answer.equals("y") && !answer.equals("yes")) {
            throw new IllegalArgumentException(PARKING_NOT_CONFIRMED);
        }
    }

    /**
     * Tells how many stations are already on the level and which ones (forum 11/12). It is only a warning:
     * the station can still be registered there.
     *
     * @param level the level chosen
     * @param id    the ID of the station being registered, not counted
     */
    private void warnStationsOn(double level, String id) {
        List<RobotStation> onLevel = service.stationsOnLevel(level, id);
        if (onLevel.isEmpty()) {
            return;
        }
        List<String> names = new ArrayList<>();
        for (RobotStation station : onLevel) {
            names.add(station.id() + " " + station.name());
        }
        out.println("Warning: level " + MallPlaceReader.levelText(level) + " already has " + onLevel.size()
                + (onLevel.size() == 1 ? " station: " : " stations: ") + String.join(", ", names) + ".");
    }

    /**
     * The name, as the client asked in the forum (03/12): the administrator types the first part, the
     * system shows the complete name "&lt;name&gt;, near &lt;place&gt;", and Enter accepts it or another
     * name can be typed.
     *
     * @param id    the ID of the station
     * @param place the place chosen for the station
     * @return the name chosen
     * @throws IllegalArgumentException if the name is missing, too long or used by another station
     */
    private String chooseName(String id, MallPlaceOption place) {
        out.print("Name (\"" + RobotStationService.NEAR + place.name() + "\" is added after it): ");
        String suggested = service.suggestName(readLine(), place);
        out.print("Complete name [" + suggested + "]: ");
        String typed = readLine();
        return service.checkName(id, typed.isEmpty() ? suggested : typed);
    }

    /**
     * Reads a level and checks that it is one of the mall.
     *
     * @param levels the levels of the mall
     * @return the level typed
     * @throws IllegalArgumentException if it is not a number or not a level of the mall
     */
    private double readLevel(List<Double> levels) {
        try {
            double level = Double.parseDouble(readLine());
            if (!levels.contains(level)) {
                throw new IllegalArgumentException(INVALID_LEVEL);
            }
            return level;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(INVALID_LEVEL);
        }
    }

    /**
     * Reads the capacity and checks it with the service (AC4).
     *
     * @return the capacity typed
     * @throws IllegalArgumentException if it is not a number or not an even number from 6 to 12
     */
    private int readCapacity() {
        int capacity;
        try {
            capacity = Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            capacity = -1;
        }
        service.checkCapacity(capacity);
        return capacity;
    }

    /** @return the next line typed, without spaces around it, or "" if the input ended */
    private String readLine() {
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }
}
