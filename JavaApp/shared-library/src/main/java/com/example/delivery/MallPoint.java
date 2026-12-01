package com.example.delivery;

/**
 * A point of the mall: level and location (USLP17). Used for the stations, the shops,
 * the elevators and the delivery spot.
 *
 * @param level     level number (0, 0.5, -1...)
 * @param longitude longitude in degrees
 * @param latitude  latitude in degrees
 */
public record MallPoint(double level, double longitude, double latitude) {

    /** Radius of the Earth in metres, used by the haversine formula (D9). */
    static final double EARTH_RADIUS_M = 6_371_000;

    /**
     * Validates the point.
     *
     * @throws IllegalArgumentException if the longitude or the latitude is out of range
     */
    public MallPoint {
        if(longitude < -180 || longitude > 180 || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("The point is out of range.");
        }
    }

    /**
     * Straight-line horizontal distance to another point, in metres (haversine formula, D9).
     * The level does not count: a level change is counted in minutes by the trip rules.
     *
     * @param other the other point
     * @return the distance in metres
     */
    public double distanceTo(MallPoint other) {
        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(other.latitude);
        double dlat = lat2 - lat1;
        double dlon = Math.toRadians(other.longitude - longitude);

        double a = Math.sin(dlat / 2) * Math.sin(dlat / 2) + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dlon / 2) * Math.sin(dlon / 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(a));
    }

    /**
     * True if both points are on the same level.
     *
     * @param other the other point
     * @return true if the levels are equal
     */
    public boolean sameLevel(MallPoint other) {
        return Double.compare(level, other.level) == 0;
    }
}