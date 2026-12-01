package com.example.delivery;

/**
 * An elevator of the mall (USLP17 D8). It serves every level at the same point (A4), so only
 * the longitude and latitude are kept; the level comes from where the robot uses it.
 *
 * @param name      name of the elevator, as in the map
 * @param longitude longitude of the elevator
 * @param latitude  latitude of the elevator
 */
public record Elevator(String name, double longitude, double latitude) {
}