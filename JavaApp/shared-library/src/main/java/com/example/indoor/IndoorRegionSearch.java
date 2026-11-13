package com.example.indoor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;

/**
 * Finds the amenities and shops of a given type inside a 3D region of the shopping location (USEI09).
 *
 * <p>It builds, once, the conversion to metres of the places ({@link LocalProjection}, D4) and the
 * balanced 3D tree of the establishments ({@link IndoorKdTree}). For each search, the corners
 * [longitude, latitude, altitude in metres] are converted with the same projection, the tree gives
 * the points inside the box, and the type filter is applied outside the tree, so the tree stays
 * general for USEI10.</p>
 */
public class IndoorRegionSearch {

    /** Number of values of a corner: longitude, latitude and altitude. */
    private static final int CORNER_VALUES = 3;

    /** Order of the points found: id of the place, then altitude. */
    private static final Comparator<IndoorPoint> BY_ID_THEN_ALTITUDE =
            Comparator.comparing((IndoorPoint p) -> p.feature().getId()).thenComparingDouble(IndoorPoint::z);

    private final LocalProjection projection;
    private final IndoorKdTree tree;

    /**
     * Prepares the search over the given places: builds the projection and the 3D tree.
     *
     * @param places the places read from the map
     * @throws IllegalArgumentException if the list is null
     */
    public IndoorRegionSearch(List<IndoorFeature> places) {
        this.projection = LocalProjection.of(places);
        this.tree = IndoorKdTree.build(places, projection);
    }

    /**
     * Finds the places of a type whose location point is inside the region, limits included.
     *
     * @param type    the amenity or shop value, case-sensitive
     * @param cornerA one corner [longitude, latitude, altitude in metres]
     * @param cornerB the opposite corner [longitude, latitude, altitude in metres]
     * @return each place found once, sorted by id; empty if none
     * @throws IllegalArgumentException if the type is null or blank, or a corner is invalid
     */
    public List<IndoorFeature> find(String type, double[] cornerA, double[] cornerB) {
        TreeMap<String, IndoorFeature> byId = new TreeMap<>();     // D9: no repeats, sorted by id
        for (IndoorPoint point : findPoints(type, cornerA, cornerB)) {
            byId.putIfAbsent(point.feature().getId(), point.feature());
        }
        return new ArrayList<>(byId.values());
    }

    /**
     * Same search as {@link #find}, but gives the points found: one per place and per level inside the region.
     *
     * @param type    the amenity or shop value, case-sensitive
     * @param cornerA one corner [longitude, latitude, altitude in metres]
     * @param cornerB the opposite corner [longitude, latitude, altitude in metres]
     * @return the points found, sorted by the id of the place and then by altitude; empty if none
     * @throws IllegalArgumentException if the type is null or blank, or a corner is invalid
     */
    public List<IndoorPoint> findPoints(String type, double[] cornerA, double[] cornerB) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("The type cannot be empty (for example restaurant).");
        }
        validateCorner(cornerA, "A");
        validateCorner(cornerB, "B");
        String wanted = type.trim();

        double[] a = toMetres(cornerA);
        double[] b = toMetres(cornerB);
        double[] min = new double[CORNER_VALUES];
        double[] max = new double[CORNER_VALUES];
        for (int axis = 0; axis < CORNER_VALUES; axis++) {                // D8: corners in any order
            min[axis] = Math.min(a[axis], b[axis]);
            max[axis] = Math.max(a[axis], b[axis]);
        }

        List<IndoorPoint> found = new ArrayList<>();
        for (IndoorPoint point : tree.inRegion(min, max)) {
            if (matches(point.feature(), wanted)) {
                found.add(point);
            }
        }
        found.sort(BY_ID_THEN_ALTITUDE);
        return found;
    }

    /** D9: the type is equal (case-sensitive) to the amenity or to the shop value. */
    private static boolean matches(IndoorFeature place, String type) {
        return type.equals(place.getAmenity()) || type.equals(place.getShop());
    }

    private double[] toMetres(double[] corner) {
        return new double[]{projection.x(corner[0]), projection.y(corner[1]), corner[2]};
    }

    private static void validateCorner(double[] corner, String name) {
        if (corner == null) {
            throw new IllegalArgumentException("Corner " + name + " is missing.");
        }
        if (corner.length != CORNER_VALUES) {
            throw new IllegalArgumentException("Corner " + name
                    + " needs 3 values (longitude, latitude, altitude), not " + corner.length + ".");
        }
        for (double value : corner) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Corner " + name + " has an invalid value: " + value + ".");
            }
        }
    }

    /** @return the 3D tree of the establishments */
    public IndoorKdTree getTree() {
        return tree;
    }

    /** @return the conversion of longitude and latitude to metres */
    public LocalProjection getProjection() {
        return projection;
    }
}
