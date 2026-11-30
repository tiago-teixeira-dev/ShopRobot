package com.example.export;

/**
 * One row of export-robots.csv (USLP18 AC6): the current data of a robot of the exported sub-orders.
 *
 * <p>A robot that is not in a station (for example BUSY) has no station, level or point:
 * those values are null and written as empty fields (A3).</p>
 *
 * @param robotId    id of the robot
 * @param battery    battery percentage
 * @param status     state of the robot (READY, BUSY, CHARGING, MAINTENANCE)
 * @param stationId  id of its station, or null
 * @param level      level of its station, or null
 * @param longitude  longitude of its station, or null
 * @param latitude   latitude of its station, or null
 * @param maxWeight  maximum weight in kg
 * @param maxVolume  maximum volume in litres
 * @param cooling    true if the robot is refrigerated
 */
public record ExportRobot(String robotId, double battery, String status, String stationId, Double level,
                          Double longitude, Double latitude, double maxWeight, double maxVolume, boolean cooling) {
}