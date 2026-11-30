package com.example.export;

/**
 * One row of export-stations.csv (USLP18 AC7): a station of the exported robots.
 *
 * @param stationId   id of the station
 * @param name        name of the station
 * @param level       level of the station
 * @param longitude   longitude of the station
 * @param latitude    latitude of the station
 * @param maxCapacity maximum number of robots
 */
public record ExportStation(String stationId, String name, double level,
                            double longitude, double latitude, int maxCapacity) {
}