package com.example.navigation;

/**
 * A point of the mall (row of {@code vertices.csv}): where a robot can stand, with its level.
 *
 * <p>Two vertices are the same when they have the same id, because the id is unique in the file.
 * The graph of the lessons uses the vertex as a map key, so {@code equals} and {@code hashCode}
 * only look at the id.</p>
 */
public final class NavVertex {

    private final int id;
    private final double longitude;
    private final double latitude;
    private final double x;
    private final double y;
    private final double z;
    private final double level;

    public NavVertex(int id, double longitude, double latitude, double x, double y, double z, double level) {
        this.id = id;
        this.longitude = longitude;
        this.latitude = latitude;
        this.x = x;
        this.y = y;
        this.z = z;
        this.level = level;
    }

    /** Vertex with only an id and a level, enough for most uses and tests. */
    public static NavVertex of(int id, double level) {
        return new NavVertex(id, 0, 0, 0, 0, 0, level);
    }

    public int id() {
        return id;
    }

    public double longitude() {
        return longitude;
    }

    public double latitude() {
        return latitude;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double z() {
        return z;
    }

    public double level() {
        return level;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof NavVertex other && other.id == id);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "V" + id;
    }
}
