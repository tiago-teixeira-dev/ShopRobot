package com.example.domain;

import java.util.Set;

/**
 * Represents a service robot in the ShopRobot system.
 * This class holds the robot's capabilities, battery status, and current location.
 */
public class Robot {
    /** Status of a robot that is parked and can take a new order. */
    public static final String READY = "READY";
    /** Status of a robot that is out doing a delivery. */
    public static final String BUSY = "BUSY";
    /** Status of a robot that is charging its battery. */
    public static final String CHARGING = "CHARGING";
    /** Status of a robot that is under maintenance. */
    public static final String MAINTENANCE = "MAINTENANCE";

    private static final Set<String> VALID_STATUSES = Set.of(READY, BUSY, CHARGING, MAINTENANCE);

    private String id;
    private double maxWeight;
    private double maxVolume;
    private boolean hasCooling;
    private int batteryPct;
    private String status;
    private String stationId;

    /**
     * Constructs a new Robot instance.
     *
     * @param id          The unique identifier of the robot.
     * @param maxWeight   The maximum weight capacity the robot can carry (in kg).
     * @param maxVolume   The maximum volume capacity of the robot (in liters).
     * @param hasCooling  True if the robot supports refrigerated transport, false otherwise.
     * @param batteryPct  The current battery level percentage (0-100).
     * @param status      The current operational status (e.g., READY, CHARGING, BUSY).
     * @param stationId   The unique identifier of the station where the robot is parked or assigned.
     */
    public Robot(String id, double maxWeight, double maxVolume, boolean hasCooling, int batteryPct, String status, String stationId) {
        this.id = id;
        this.maxWeight = maxWeight;
        this.maxVolume = maxVolume;
        this.hasCooling = hasCooling;
        this.batteryPct = batteryPct;
        this.status = status;
        this.stationId = stationId;
    }

    /** @return The unique identifier of the robot. */
    public String getId() { return id; }

    /** @return The maximum weight capacity in kg. */
    public double getMaxWeight() { return maxWeight; }

    /** @return The maximum volume capacity in liters. */
    public double getMaxVolume() { return maxVolume; }

    /** @return True if the robot can carry refrigerated items. */
    public boolean hasCooling() { return hasCooling; }

    /** @return The current battery percentage. */
    public int getBatteryPct() { return batteryPct; }

    /** @return The current status of the robot. */
    public String getStatus() { return status; }

    /**
     * Changes the operational status of the robot.
     *
     * @param status the new status: READY, BUSY, CHARGING or MAINTENANCE
     * @throws IllegalArgumentException if the status is null or not one of the valid values
     */
    public void setStatus(String status) {
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Invalid robot status '" + status
                    + "' for robot " + id + ". Valid values: READY, BUSY, CHARGING, MAINTENANCE.");
        }
        this.status = status;
    }

    /** @return The ID of the station where the robot is currently located. */
    public String getStationId() { return stationId; }

    @Override
    public String toString() {
        return "Robot{id='" + id + "', status='" + status + "', battery=" + batteryPct + "%}";
    }
}