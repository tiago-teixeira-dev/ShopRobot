package com.example.apptwo.importer;

/**
 * One corner of an area, as read from the GeoJSON file.
 *
 * @param latitude  latitude in degrees
 * @param longitude longitude in degrees
 */
public record Coordinate(double latitude, double longitude) {
}