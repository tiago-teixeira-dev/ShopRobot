package com.example.indoor;

import java.util.List;

/**
 * Converts longitude and latitude to metres around a reference point (USEI09, decision D4).
 *
 * <p>It uses the equirectangular (flat-earth) projection, angles in radians:</p>
 * <pre>
 *   x = R * cos(lat0) * (lon - lon0)
 *   y = R * (lat - lat0)
 * </pre>
 * <p>The reference point (lon0, lat0) is at (0, 0) m. The error is a few centimetres in a
 * shopping location of a few hundred metres. The same projection must be used for the places
 * and for the corners of a region. This class knows nothing about places or the 3D tree,
 * except to find the reference point of a list of places.</p>
 */
public class LocalProjection {

    /** Mean radius of the Earth, in metres. */
    public static final double EARTH_RADIUS = 6_371_000.0;

    private final double refLongitude;
    private final double refLatitude;
    /** R * cos(lat0): metres per radian of longitude at the reference latitude. */
    private final double metresPerRadianOfLongitude;

    /**
     * Creates a projection around a reference point.
     *
     * @param refLongitude longitude of the reference point, in degrees
     * @param refLatitude  latitude of the reference point, in degrees
     */
    public LocalProjection(double refLongitude, double refLatitude) {
        this.refLongitude = refLongitude;
        this.refLatitude = refLatitude;
        this.metresPerRadianOfLongitude = EARTH_RADIUS * Math.cos(Math.toRadians(refLatitude));
    }

    /**
     * Creates the projection of a list of places: the reference point is the lowest longitude
     * and the lowest latitude of their locations (they can come from different places).
     *
     * @param places the places
     * @return the projection around that reference point, or around (0, 0) if the list is empty
     * @throws IllegalArgumentException if the list is null
     */
    public static LocalProjection of(List<IndoorFeature> places) {
        if (places == null) {
            throw new IllegalArgumentException("The list of places cannot be null.");
        }
        if (places.isEmpty()) {
            return new LocalProjection(0.0, 0.0);
        }
        double minLongitude = Double.POSITIVE_INFINITY;
        double minLatitude = Double.POSITIVE_INFINITY;
        for (IndoorFeature place : places) {
            GeoPoint location = place.getLocation();
            minLongitude = Math.min(minLongitude, location.longitude());
            minLatitude = Math.min(minLatitude, location.latitude());
        }
        return new LocalProjection(minLongitude, minLatitude);
    }

    /**
     * Converts a longitude to metres: {@code x = R * cos(lat0) * (lon - lon0)}.
     *
     * @param longitude longitude in degrees
     * @return x in metres, negative west of the reference point
     */
    public double x(double longitude) {
        return metresPerRadianOfLongitude * Math.toRadians(longitude - refLongitude);
    }

    /**
     * Converts a latitude to metres: {@code y = R * (lat - lat0)}.
     *
     * @param latitude latitude in degrees
     * @return y in metres, negative south of the reference point
     */
    public double y(double latitude) {
        return EARTH_RADIUS * Math.toRadians(latitude - refLatitude);
    }
}
