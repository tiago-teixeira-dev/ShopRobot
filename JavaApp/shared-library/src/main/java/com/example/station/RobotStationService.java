package com.example.station;

import com.example.dao.DeliverySpotDao;
import com.example.dao.RobotStationDao;
import com.example.domain.MallPlaceOption;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Business rules of the registration of a robot station (USLP14).
 *
 * <p>The ID follows the pattern of stations.csv: "S" and three digits. The system suggests the next
 * free ID, but another one can be typed. The name is unique. The capacity is an even number from
 * 6 to 12. The location is a place of a level, chosen as the delivery spot of USLP13, with the same
 * places ({@link DeliverySpotDao}). A registration with an ID that already exists updates that
 * station, and its ID never changes (forum, 24/11 and 27/11).</p>
 */
public class RobotStationService {

    /** Pattern of the station IDs of stations.csv. */
    public static final String ID_PATTERN = "S\\d{3}";
    /** Smallest capacity (robot spots). */
    public static final int MIN_CAPACITY = 6;
    /** Biggest capacity (robot spots). */
    public static final int MAX_CAPACITY = 12;
    /** Longest name, the size of ROBOT_STATION.name. */
    public static final int MAX_NAME_LENGTH = 50;
    /** Text between the name and the place in the complete name (forum, 03/12). */
    public static final String NEAR = ", near ";
    /** Category of a car park in the map file (amenity=parking). */
    public static final String PARKING_CATEGORY = "amenity";
    /** Type of a car park in the map file (amenity=parking). */
    public static final String PARKING_TYPE = "parking";

    private final RobotStationDao stations;
    private final DeliverySpotDao places;

    /**
     * Creates the service.
     *
     * @param stations reads and saves the stations
     * @param places   reads the levels and the places of a level (USLP13)
     */
    public RobotStationService(RobotStationDao stations, DeliverySpotDao places) {
        this.stations = stations;
        this.places = places;
    }

    /** @return every station, ordered by ID */
    public List<RobotStation> stations() {
        return stations.findAll();
    }

    /** @return the next ID after the biggest one, for example "S007"; "S001" if there is none */
    public String suggestId() {
        int biggest = 0;
        for (RobotStation station : stations.findAll()) {
            if (station.id().matches(ID_PATTERN)) {
                biggest = Math.max(biggest, Integer.parseInt(station.id().substring(1)));
            }
        }
        return String.format("S%03d", biggest + 1);
    }

    /**
     * @param id the ID of a station
     * @return the station with that ID, or empty if there is none
     */
    public Optional<RobotStation> find(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String wanted = id.trim();
        return stations.findAll().stream().filter(s -> s.id().equals(wanted)).findFirst();
    }

    /**
     * Checks the ID (AC2): "S" and three digits, as in stations.csv.
     *
     * @param id the ID typed
     * @return the ID without the spaces around it
     * @throws IllegalArgumentException if it is missing or does not follow the pattern
     */
    public String checkId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("The ID is required.");
        }
        String trimmed = id.trim();
        if (!trimmed.matches(ID_PATTERN)) {
            throw new IllegalArgumentException("The ID must be S followed by three digits, for example S007.");
        }
        return trimmed;
    }

    /**
     * Checks the name (AC1): required, at most 50 characters (ROBOT_STATION.name) and not used by
     * another station (forum, 27/11).
     *
     * @param id   the ID of the station being registered
     * @param name the name typed
     * @return the name without the spaces around it
     * @throws IllegalArgumentException if it is missing or another station has it
     */
    public String checkName(String id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The name is required.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("The name must have at most " + MAX_NAME_LENGTH + " characters.");
        }
        for (RobotStation other : stations.findAll()) {
            if (other.name().equalsIgnoreCase(trimmed) && !other.id().equals(id == null ? null : id.trim())) {
                throw new IllegalArgumentException("The name " + other.name()
                        + " is already used by station " + other.id() + ".");
            }
        }
        return trimmed;
    }

    /**
     * Suggests the complete name of a station from the name typed and its place (forum, 03/12): for
     * example "Estação Entrada Norte" near FNAC gives "Estação Entrada Norte, near FNAC". The
     * administrator can accept it or type another name.
     *
     * @param prefix the name typed, without the place
     * @param place  the place chosen for the station
     * @return the name followed by ", near " and the name of the place; the name typed if it already
     *         ends that way
     * @throws IllegalArgumentException if the name typed is missing
     */
    public String suggestName(String prefix, MallPlaceOption place) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("The name is required.");
        }
        String trimmed = prefix.trim();
        String near = NEAR + place.name();
        return trimmed.endsWith(near) ? trimmed : trimmed + near;
    }

    /**
     * Checks the capacity (AC4): an even number from 6 to 12.
     *
     * @param capacity the number of robot spots
     * @throws IllegalArgumentException if it is not 6, 8, 10 or 12
     */
    public void checkCapacity(int capacity) {
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY || capacity % 2 != 0) {
            throw new IllegalArgumentException("The capacity must be an even number from "
                    + MIN_CAPACITY + " to " + MAX_CAPACITY + ".");
        }
    }

    /** @return the level numbers of the mall, in ascending order (as in USLP13) */
    public List<Double> levels() {
        return places.findLevels();
    }

    /**
     * @param level a level of the mall
     * @return the places of that level where a station can be, as the delivery spots of USLP13
     */
    public List<MallPlaceOption> placesOf(double level) {
        return places.findPlacesByLevel(level);
    }

    /**
     * Whether a level is a customers' parking level: one of its places is a car park (amenity, parking).
     * Usually these levels have no robot station, so the administrator is warned and asked to confirm,
     * but it is not forbidden (forum 11/12).
     *
     * @param placesOfLevel the places of the level, as given by {@link #placesOf(double)}
     * @return true if one of them is a car park
     */
    public boolean isParkingLevel(List<MallPlaceOption> placesOfLevel) {
        for (MallPlaceOption place : placesOfLevel) {
            if (PARKING_CATEGORY.equals(place.category()) && PARKING_TYPE.equals(place.type())) {
                return true;
            }
        }
        return false;
    }

    /**
     * The other stations on a level (forum 11/12): any number of stations is allowed on a level, but the
     * administrator is told which ones are already there.
     *
     * @param level    a level of the mall
     * @param exceptId the ID of the station being registered, left out (it may already be on that level)
     * @return the stations on that level, ordered by ID; a station whose level is not known is left out
     */
    public List<RobotStation> stationsOnLevel(double level, String exceptId) {
        String except = exceptId == null ? null : exceptId.trim();
        List<RobotStation> onLevel = new ArrayList<>();
        for (RobotStation station : stations.findAll()) {
            if (station.level() != null && station.level() == level && !station.id().equals(except)) {
                onLevel.add(station);
            }
        }
        return onLevel;
    }

    /**
     * Checks the data and saves the station: a new one, or the station with that ID updated.
     *
     * @param id       the ID, "S" and three digits
     * @param name     the name, unique among the stations
     * @param capacity an even number from 6 to 12
     * @param place    the place the station is near
     * @return the saved station, whether it is new, and the warnings
     * @throws IllegalArgumentException with a clear message if the data is not valid
     * @throws com.example.dao.DaoException if the database refuses it (for example a capacity
     *                                      smaller than the robots of the station)
     */
    public StationRegistration register(String id, String name, int capacity, MallPlaceOption place) {
        String stationId = checkId(id);
        String stationName = checkName(stationId, name);
        checkCapacity(capacity);
        if (place == null) {
            throw new IllegalArgumentException("The location is required.");
        }

        // forum 27/11 and 02/12: another station near the same place is allowed, with a warning
        List<String> warnings = new ArrayList<>();
        for (RobotStation other : stations.findAll()) {
            if (!other.id().equals(stationId) && other.place() != null
                    && other.place().areaId() == place.areaId()) {
                warnings.add("Station " + other.id() + " " + other.name() + " is already near " + place.name() + ".");
            }
        }

        boolean created = stations.save(stationId, stationName, capacity, place.areaId());
        return new StationRegistration(new RobotStation(stationId, stationName, capacity, place), created, warnings);
    }
}
