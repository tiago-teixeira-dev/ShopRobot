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
}