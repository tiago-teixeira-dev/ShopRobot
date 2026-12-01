package com.example.delivery;

/**
 * A robot that can be used for a trip (USLP17 D4): READY, with a station and free in the time window.
 *
 * @param robotId      id of the robot, for example "R0002"
 * @param battery      current battery, in percent
 * @param maxWeight    maximum weight it carries, in kg
 * @param maxVolume    maximum volume it carries, in litres
 * @param refrigerated true if it is refrigerated
 * @param stationId    id of its station
 * @param station      point of its station
 */
public record AvailableRobot(String robotId, double battery, double maxWeight, double maxVolume,
                             boolean refrigerated, String stationId, MallPoint station) {
}