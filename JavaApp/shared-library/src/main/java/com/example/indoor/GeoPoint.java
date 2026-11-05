package com.example.indoor;

/**
 * A point of the map, in the GeoJSON order [longitude, latitude] (USEI06).
 *
 * @param longitude longitude in degrees (horizontal x after the metric conversion)
 * @param latitude  latitude in degrees (horizontal y after the metric conversion)
 */
public record GeoPoint(double longitude, double latitude) {
}
