package com.example.domain;

import java.util.HashMap;
import java.util.Map;

/**
 * Central repository class that holds the in-memory state of the system data.
 * <p>
 * HashMap is selected as the primary data structure to ensure O(1) time complexity
 * for insertion and retrieval operations based on the entity's unique ID, ensuring
 * efficient performance for medium and large datasets as requested by ESINF constraints.
 * </p>
 */
public class SystemData {
    private Map<String, Robot> robots;
    private Map<String, Station> stations;
    private Map<String, Order> orders;

    /**
     * Initializes the data structures.
     */
    public SystemData() {
        this.robots = new HashMap<>();
        this.stations = new HashMap<>();
        this.orders = new HashMap<>();
    }

    /** @return A map containing all imported robots, indexed by their ID. */
    public Map<String, Robot> getRobots() { return robots; }

    /** @return A map containing all imported stations, indexed by their ID. */
    public Map<String, Station> getStations() { return stations; }

    /** @return A map containing all imported orders, indexed by their ID. */
    public Map<String, Order> getOrders() { return orders; }

    /**
     * Counts the robots parked in a station.
     * <p>
     * The occupancy is derived, not stored: a robot is parked in a station when its station id
     * matches and it is not BUSY. A robot that becomes BUSY leaves the station and frees its spot.
     * Time complexity: O(R), one pass over the robots.
     * </p>
     *
     * @param stationId the station id
     * @return the number of robots parked in the station
     * @throws IllegalArgumentException if the station does not exist
     */
    public int countParkedRobots(String stationId) {
        requireStation(stationId);
        int parked = 0;
        for (Robot robot : robots.values()) {
            if (stationId.equals(robot.getStationId()) && !Robot.BUSY.equals(robot.getStatus())) {
                parked++;
            }
        }
        return parked;
    }

    /**
     * Returns how many free spots a station has.
     * <p>Time complexity: O(R), because the parked robots are counted.</p>
     *
     * @param stationId the station id
     * @return the station capacity minus the robots parked in it
     * @throws IllegalArgumentException if the station does not exist
     */
    public int freeSpots(String stationId) {
        return requireStation(stationId).getMaxCapacity() - countParkedRobots(stationId);
    }

    /**
     * Returns the station with the given id.
     */
    private Station requireStation(String stationId) {
        Station station = stations.get(stationId);
        if (station == null) {
            throw new IllegalArgumentException("Station not found: " + stationId);
        }
        return station;
    }
}