package com.example.domain;

/**
 * A robot of the fleet imported from robots.csv (USLP08, USLP15).
 *
 * @param stationId the station where the robot is parked (USLP15); null for a robot without a station
 */
public record FleetRobot(String id, String name, double maxWeight, double maxVolume,
                         boolean refrigerated, int batteryLevel, String state, String stationId) {

    /** Robot without a station, the form used before USLP15. */
    public FleetRobot(String id, String name, double maxWeight, double maxVolume,
                      boolean refrigerated, int batteryLevel, String state) {
        this(id, name, maxWeight, maxVolume, refrigerated, batteryLevel, state, null);
    }

    /** Builds the robot name from its id: "R0002" gives "ShopRobot 2" (USLP15 AC5). */
    public static String nameFor(String robotId) {
        return "ShopRobot " + Integer.parseInt(robotId.substring(1));
    }
}
