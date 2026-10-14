package com.example.domain;

/**
 * Represents a service robot in the ShopRobot system.
 * This class holds the robot's capabilities, battery status, and current location.
 */
public class Robot {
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

    /** @return The ID of the station where the robot is currently located. */
    public String getStationId() { return stationId; }

    @Override
    public String toString() {
        return "Robot{id='" + id + "', status='" + status + "', battery=" + batteryPct + "%}";
    }
}