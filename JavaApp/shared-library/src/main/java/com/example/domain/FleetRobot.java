package com.example.domain;

/**
 * A robot of the fleet imported from robots.csv (USLP08).
 */
public record FleetRobot(String id, String name, double maxWeight, double maxVolume,
                         boolean refrigerated, int batteryLevel, String state) {

    /** Builds the robot name from its id: "R0002" gives "ShopRobot 2" (AC3). */
    public static String nameFor(String robotId) {
        throw new UnsupportedOperationException("Not implemented yet: USLP08 (#130)");
    }
}
