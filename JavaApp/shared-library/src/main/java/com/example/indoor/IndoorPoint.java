package com.example.indoor;

/**
 * One point of the 3D tree of establishments (USEI09): a place at one of its levels,
 * in metres, with a link to the original place.
 *
 * @param x       x in metres (from the longitude)
 * @param y       y in metres (from the latitude)
 * @param z       altitude of the level, in metres
 * @param feature the original place
 */
public record IndoorPoint(double x, double y, double z, IndoorFeature feature) {

    /**
     * Coordinate of the point on one axis.
     *
     * @param axis 0 for x, 1 for y, 2 for z
     * @return the coordinate on that axis
     */
    public double coordinate(int axis) {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#187)");
    }
}
