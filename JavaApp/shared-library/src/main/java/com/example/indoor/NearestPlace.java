package com.example.indoor;

/**
 * Result of the nearest search (USEI10): the original place, the altitude of the level
 * where it was found and its 3D distance to the customer.
 *
 * @param place    the original place of USEI06 (not a copy, AC2)
 * @param altitude altitude of the level of the place that is nearest, in metres
 * @param distance 3D distance to the customer, in metres
 */
public record NearestPlace(IndoorFeature place, double altitude, double distance) {
}