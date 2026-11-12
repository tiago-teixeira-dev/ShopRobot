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
     * @throws IllegalArgumentException if the axis is not 0, 1 or 2
     */
    public double coordinate(int axis) {
        return switch (axis) {
            case 0 -> x;
            case 1 -> y;
            case 2 -> z;
            default -> throw new IllegalArgumentException("The axis must be 0 (x), 1 (y) or 2 (z), not " + axis + ".");
        };
    }
}
