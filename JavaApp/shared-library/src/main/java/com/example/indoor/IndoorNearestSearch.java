package com.example.indoor;

import java.util.List;
import java.util.Optional;

/**
 * Finds the nearest amenity or shop of a type to the position of a customer, on any level (USEI10).
 *
 * <p>It builds, once, the projection to metres and the 3D tree of USEI09 ({@link LocalProjection},
 * {@link IndoorKdTree}). For each search, the position [longitude, latitude, altitude in metres]
 * is converted with the same projection and the tree gives the nearest points that pass the
 * type and category filter. Neither the places nor the tree are changed.</p>
 */
public class IndoorNearestSearch {

    /**
     * Number of values of a position: longitude, latitude and altitude.
     */
    private static final int POSITION_VALUES = 3;

    private final LocalProjection projection;
    private final IndoorKdTree tree;

    private IndoorNearestSearch(LocalProjection projection, IndoorKdTree tree) {
        this.projection = projection;
        this.tree = tree;
    }

    /**
     * Prepares the search over the given places: builds the projection and the 3D tree (AC1).
     *
     * <p>Complexity: O(p log² p), p = points (one per establishment and per level): the build of the 3D tree sorts
     * the points by the axis at each of its log p levels.</p>
     *
     * @param places the places of the map
     * @return the search
     * @throws IllegalArgumentException if the list is null
     */
    public static IndoorNearestSearch of(List<IndoorFeature> places) {
        LocalProjection projection = LocalProjection.of(places);
        return new IndoorNearestSearch(projection, IndoorKdTree.build(places, projection));
    }

    /**
     * Finds the nearest place of a type to the position of the customer (AC3 to AC6).
     *
     * <p>Complexity: O(log p) on average, O(p) in the worst case, as {@link IndoorKdTree#nearest}.</p>
     *
     * @param position the customer: [longitude, latitude, altitude in metres]
     * @param type     the amenity or shop value, case-sensitive (AC5)
     * @param category where the type is looked for (AC3)
     * @return the nearest place, with the altitude of its level and the distance; when several are
     * at the same distance, the one with the smallest id; empty if no place has the type (AC6)
     * @throws IllegalArgumentException if the position, the type or the category is invalid
     */
    public Optional<NearestPlace> find(double[] position, String type, PlaceCategory category) {
        if (position == null || position.length != POSITION_VALUES) {
            throw new IllegalArgumentException("The position needs 3 values (longitude, latitude, altitude).");
        }

        for (double value : position) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("The position has an invalid value: " + value + ".");
            }
        }

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("The type cannot be empty (for example restaurant).");
        }

        if (category == null) {
            throw new IllegalArgumentException("The category is required (amenity, shop or both).");
        }

        String wanted = type.trim();
        double[] target = {projection.x(position[0]), projection.y(position[1]), position[2]};
        List<IndoorPoint> found = tree.nearest(target, place -> category.matches(place, wanted));

        if (found.isEmpty()) {
            return Optional.empty();
        }
        IndoorPoint point = found.get(0);

        return Optional.of(new NearestPlace(point.feature(), point.z(), distance(point, target)));
    }

    /**
     * 3D distance between a point of the tree and the target, in metres.
     */
    private static double distance(IndoorPoint point, double[] target) {
        double dx = point.x() - target[0];
        double dy = point.y() - target[1];
        double dz = point.z() - target[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * @return the 3D tree of the establishments
     */
    public IndoorKdTree getTree() {
        return tree;
    }
}