package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of the balanced 3D tree of establishments {@link IndoorKdTree} (USEI09, AC1 to AC4).
 *
 * <p>Written first (TDD): the build tests (AC1, AC2) with the tree (#187), the region search tests
 * (AC3, AC4) with #188. They build the places by hand, so they do not depend on the map reader.
 * The tree has one node per distinct coordinate (D10), so the balance is counted in nodes.</p>
 */
class IndoorKdTreeTest {

    private static final double LON0 = -8.656;
    private static final double LAT0 = 41.18;
    /** Distance between two neighbour places of the grid: about 8 m on x and 11 m on y. */
    private static final double STEP = 0.0001;
    /** Distance used to put a point just outside a limit, in metres. */
    private static final double OUTSIDE = 0.001;
    private static final double BIG = 1e9;

    private final LocalProjection projection = new LocalProjection(LON0, LAT0);

    private static IndoorFeature place(String id, String amenity, String shop,
                                       double longitude, double latitude, List<Double> levels) {
        return new IndoorFeature(id, "room", "Place " + id, levels, amenity, shop,
                new GeoPoint(longitude, latitude), Map.of());
    }

    /** A clothes shop at column i and row j of the grid, on level 0. */
    private static IndoorFeature shop(String id, int i, int j) {
        return place(id, null, "clothes", LON0 + i * STEP, LAT0 + j * STEP, List.of(0.0));
    }

    /** n shops on a grid of 10 columns, with ids "id-000", "id-001", ... */
    private static List<IndoorFeature> shops(int n) {
        List<IndoorFeature> places = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            places.add(shop(String.format("id-%03d", k), k % 10, k / 10));
        }
        return places;
    }

    private static List<String> ids(List<IndoorPoint> points) {
        List<String> ids = new ArrayList<>();
        for (IndoorPoint p : points) {
            ids.add(p.feature().getId());
        }
        Collections.sort(ids);
        return ids;
    }

    /** Smallest possible height of a binary tree with n nodes: ceil(log2(n + 1)). */
    private static int minimumHeight(int n) {
        return 32 - Integer.numberOfLeadingZeros(n);
    }

    /** Every point of the tree, read without the region search. */
    private static List<IndoorPoint> everything(IndoorKdTree tree) {
        return tree.points();
    }

    // ---------------------------------------------------------------- AC1

    @Test
    @DisplayName("AC1 - only the rooms and areas with a shop or an amenity are indexed")
    void onlyEstablishmentsAreIndexed() {
        List<IndoorFeature> places = List.of(
                place("way/1", null, "clothes", LON0, LAT0, List.of(0.0)),
                place("way/2", "cafe", null, LON0 + STEP, LAT0, List.of(0.0)),
                place("way/3", null, null, LON0 + 2 * STEP, LAT0, List.of(0.0)));

        IndoorKdTree tree = IndoorKdTree.build(places, projection);

        assertEquals(2, tree.size());
        assertEquals(List.of("way/1", "way/2"), ids(everything(tree)));
    }

    @Test
    @DisplayName("AC1 - each point is at the location of its place, in metres, and the altitude of its level")
    void pointIsAtTheLocationAndAltitude() {
        IndoorFeature cafe = place("way/1", "cafe", null, LON0 + STEP, LAT0 + 2 * STEP, List.of(1.0));

        List<IndoorPoint> points = everything(IndoorKdTree.build(List.of(cafe), projection));

        assertEquals(1, points.size());
        IndoorPoint p = points.get(0);
        assertEquals(projection.x(LON0 + STEP), p.x(), 1e-9);
        assertEquals(projection.y(LAT0 + 2 * STEP), p.y(), 1e-9);
        assertEquals(5.0, p.z(), 1e-9);
        assertSame(cafe, p.feature());
    }

    @Test
    @DisplayName("AC1 - the tree is balanced for 0, 1, 2, 3, 7, 8 and 100 points, in any order")
    void isBalancedForAnySizeAndOrder() {
        for (int n : new int[]{0, 1, 2, 3, 7, 8, 100}) {
            List<IndoorFeature> sorted = shops(n);
            List<IndoorFeature> reversed = new ArrayList<>(sorted);
            Collections.reverse(reversed);
            List<IndoorFeature> shuffled = new ArrayList<>(sorted);
            Collections.shuffle(shuffled, new Random(42));

            for (List<IndoorFeature> order : List.of(sorted, reversed, shuffled)) {
                IndoorKdTree tree = IndoorKdTree.build(order, projection);

                assertEquals(n, tree.size(), "n = " + n);
                assertTrue(tree.isBalanced(), "n = " + n);
                assertEquals(minimumHeight(n), tree.height(), "n = " + n);
            }
        }
    }

    // ---------------------------------------------------------------- AC2

    @Test
    @DisplayName("AC2 - a place on levels [0, 1] gives 2 points, at z = 0 and z = 5, linked to the same place")
    void placeOnTwoLevelsGivesTwoPoints() {
        IndoorFeature cinema = place("way/1", "cinema", null, LON0, LAT0, List.of(0.0, 1.0));

        IndoorKdTree tree = IndoorKdTree.build(List.of(cinema), projection);
        List<IndoorPoint> points = new ArrayList<>(everything(tree));
        points.sort((a, b) -> Double.compare(a.z(), b.z()));

        assertEquals(2, tree.size());
        assertEquals(2, points.size());
        assertEquals(0.0, points.get(0).z(), 1e-9);
        assertEquals(5.0, points.get(1).z(), 1e-9);
        assertEquals(points.get(0).x(), points.get(1).x(), 1e-9);
        assertEquals(points.get(0).y(), points.get(1).y(), 1e-9);
        assertSame(cinema, points.get(0).feature());
        assertSame(cinema, points.get(1).feature());
    }

    @Test
    @DisplayName("AC2 - two places with the same coordinates are both kept")
    void placesWithTheSameCoordinatesAreBothKept() {
        List<IndoorFeature> places = List.of(
                place("way/1", "cafe", null, LON0, LAT0, List.of(0.0)),
                place("way/2", null, "bakery", LON0, LAT0, List.of(0.0)));

        IndoorKdTree tree = IndoorKdTree.build(places, projection);

        assertEquals(2, tree.size());
        assertEquals(List.of("way/1", "way/2"), ids(everything(tree)));
    }

    @Test
    @DisplayName("AC2 - two establishments at the same coordinate are one node with two features")
    void sameCoordinateIsOneNode() {
        IndoorFeature cafe = place("way/1", "cafe", null, LON0, LAT0, List.of(0.0));
        IndoorFeature bakery = place("way/2", null, "bakery", LON0, LAT0, List.of(0.0));
        IndoorFeature other = place("way/3", "cafe", null, LON0 + STEP, LAT0, List.of(0.0));

        IndoorKdTree tree = IndoorKdTree.build(List.of(other, bakery, cafe), projection);

        assertEquals(3, tree.size());
        assertEquals(2, tree.nodeCount());
        assertEquals(2, tree.height());
        assertEquals(List.of("way/1", "way/2", "way/3"), ids(everything(tree)));
    }

    @Test
    @DisplayName("AC2 - the same place on two levels is two nodes (z = 0 and z = 5)")
    void samePlaceOnTwoLevelsIsTwoNodes() {
        IndoorFeature cinema = place("way/1", "cinema", null, LON0, LAT0, List.of(0.0, 1.0));

        IndoorKdTree tree = IndoorKdTree.build(List.of(cinema), projection);

        assertEquals(2, tree.size());
        assertEquals(2, tree.nodeCount());
    }

    @Test
    @DisplayName("AC1 - the balance is counted in nodes: 100 establishments at 34 coordinates, in any order")
    void balanceIsCountedInNodes() {
        // 3 establishments per coordinate (the last coordinate has only one): 34 distinct coordinates
        List<IndoorFeature> sorted = new ArrayList<>();
        for (int k = 0; k < 100; k++) {
            int cell = k / 3;
            sorted.add(shop(String.format("id-%03d", k), cell % 10, cell / 10));
        }
        List<IndoorFeature> shuffled = new ArrayList<>(sorted);
        Collections.shuffle(shuffled, new Random(7));

        for (List<IndoorFeature> order : List.of(sorted, shuffled)) {
            IndoorKdTree tree = IndoorKdTree.build(order, projection);

            assertEquals(100, tree.size());
            assertEquals(34, tree.nodeCount());
            assertTrue(tree.isBalanced());
            assertEquals(minimumHeight(34), tree.height());
            assertEquals(100, everything(tree).size());
        }
    }

    // ---------------------------------------------------------------- NFR01

    @Test
    @DisplayName("NFR01 - a null list of places or a null projection throws IllegalArgumentException")
    void nullArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> IndoorKdTree.build(null, projection));
        assertThrows(IllegalArgumentException.class, () -> IndoorKdTree.build(shops(3), null));
    }

    // ---------------------------------------------------------------- AC3

    @Test
    @DisplayName("AC3 - a region from z = 0 to z = 5 returns the places of level 0 and level 1")
    void regionOverTwoLevels() {
        List<IndoorFeature> places = List.of(
                place("way/0", "cafe", null, LON0, LAT0, List.of(0.0)),
                place("way/1", "cafe", null, LON0, LAT0, List.of(1.0)),
                place("way/2", "cafe", null, LON0, LAT0, List.of(2.0)),
                place("way/9", "cafe", null, LON0, LAT0, List.of(-1.0)));
        IndoorKdTree tree = IndoorKdTree.build(places, projection);

        List<IndoorPoint> found = tree.inRegion(new double[]{-BIG, -BIG, 0.0}, new double[]{BIG, BIG, 5.0});

        assertEquals(List.of("way/0", "way/1"), ids(found));
    }

    // ---------------------------------------------------------------- AC4

    @Test
    @DisplayName("AC4 - a point inside the region is found")
    void pointInsideIsFound() {
        IndoorKdTree tree = IndoorKdTree.build(shops(9), projection);
        IndoorFeature middle = shops(9).get(4);
        double x = projection.x(middle.getLocation().longitude());
        double y = projection.y(middle.getLocation().latitude());

        List<IndoorPoint> found = tree.inRegion(new double[]{x - 1, y - 1, -1}, new double[]{x + 1, y + 1, 1});

        assertEquals(List.of(middle.getId()), ids(found));
    }

    @Test
    @DisplayName("AC4 - a point on each limit of the region (x, y, z min and max) is found")
    void pointOnEachLimitIsFound() {
        IndoorFeature cafe = place("way/1", "cafe", null, LON0 + STEP, LAT0 + STEP, List.of(1.0));
        IndoorKdTree tree = IndoorKdTree.build(List.of(cafe), projection);
        double[] c = {projection.x(LON0 + STEP), projection.y(LAT0 + STEP), 5.0};

        for (int axis = 0; axis < 3; axis++) {
            double[] min = {-BIG, -BIG, -BIG};
            double[] max = {BIG, BIG, BIG};
            min[axis] = c[axis];
            assertEquals(List.of("way/1"), ids(tree.inRegion(min, max)), "min of axis " + axis);

            min = new double[]{-BIG, -BIG, -BIG};
            max[axis] = c[axis];
            assertEquals(List.of("way/1"), ids(tree.inRegion(min, max)), "max of axis " + axis);
        }
    }

    @Test
    @DisplayName("AC4 - a point just outside the region on each axis is not found")
    void pointJustOutsideIsNotFound() {
        IndoorFeature cafe = place("way/1", "cafe", null, LON0 + STEP, LAT0 + STEP, List.of(1.0));
        IndoorKdTree tree = IndoorKdTree.build(List.of(cafe), projection);
        double[] c = {projection.x(LON0 + STEP), projection.y(LAT0 + STEP), 5.0};

        for (int axis = 0; axis < 3; axis++) {
            double[] min = {-BIG, -BIG, -BIG};
            double[] max = {BIG, BIG, BIG};
            min[axis] = c[axis] + OUTSIDE;
            assertTrue(tree.inRegion(min, max).isEmpty(), "below min of axis " + axis);

            min = new double[]{-BIG, -BIG, -BIG};
            max[axis] = c[axis] - OUTSIDE;
            assertTrue(tree.inRegion(min, max).isEmpty(), "above max of axis " + axis);
        }
    }

    @Test
    @DisplayName("AC4 - the search skips the branches outside the region")
    void searchSkipsBranches() {
        List<IndoorFeature> places = shops(100);
        IndoorKdTree tree = IndoorKdTree.build(places, projection);
        IndoorFeature corner = places.get(0);
        double x = projection.x(corner.getLocation().longitude());
        double y = projection.y(corner.getLocation().latitude());

        List<IndoorPoint> found = tree.inRegion(new double[]{x - 1, y - 1, -1}, new double[]{x + 1, y + 1, 1});

        assertEquals(List.of(corner.getId()), ids(found));
        assertTrue(tree.visitedNodes() < 100, "visited " + tree.visitedNodes() + " of 100 nodes");
    }

    @Test
    @DisplayName("AC4 - a node inside the region gives every establishment at its coordinate")
    void nodeInsideGivesEveryEstablishment() {
        List<IndoorFeature> places = List.of(
                place("way/1", "cafe", null, LON0, LAT0, List.of(0.0)),
                place("way/2", null, "bakery", LON0, LAT0, List.of(0.0)),
                place("way/3", "cafe", null, LON0 + 5 * STEP, LAT0, List.of(0.0)));
        IndoorKdTree tree = IndoorKdTree.build(places, projection);

        List<IndoorPoint> found = tree.inRegion(new double[]{-1, -1, 0}, new double[]{1, 1, 0});

        assertEquals(List.of("way/1", "way/2"), ids(found));
    }

    @Test
    @DisplayName("AC4 - with many equal values on the axes, the search gives the same points as checking every point")
    void sameResultAsCheckingEveryPoint() {
        // 200 places on a 5 x 5 grid and 3 levels: many equal x, y and z values (D11)
        Random random = new Random(11);
        List<IndoorFeature> places = new ArrayList<>();
        for (int k = 0; k < 200; k++) {
            places.add(place(String.format("id-%03d", k), "cafe", null,
                    LON0 + random.nextInt(5) * STEP, LAT0 + random.nextInt(5) * STEP,
                    List.of((double) random.nextInt(3))));
        }
        IndoorKdTree tree = IndoorKdTree.build(places, projection);

        for (int query = 0; query < 50; query++) {
            double[] a = {random.nextInt(5) * 8.0, random.nextInt(5) * 11.0, random.nextInt(3) * 5.0};
            double[] b = {random.nextInt(5) * 8.0, random.nextInt(5) * 11.0, random.nextInt(3) * 5.0};
            double[] min = {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2])};
            double[] max = {Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2])};

            List<String> expected = new ArrayList<>();
            for (IndoorPoint p : everything(tree)) {
                boolean inside = true;
                for (int axis = 0; axis < 3; axis++) {
                    inside &= min[axis] <= p.coordinate(axis) && p.coordinate(axis) <= max[axis];
                }
                if (inside) {
                    expected.add(p.feature().getId());
                }
            }
            Collections.sort(expected);

            assertEquals(expected, ids(tree.inRegion(min, max)), "query " + query);
        }
    }

    @Test
    @DisplayName("NFR01 - a null corner or a corner without 3 values throws IllegalArgumentException")
    void invalidBoxIsRejected() {
        IndoorKdTree tree = IndoorKdTree.build(shops(3), projection);
        double[] ok = {0, 0, 0};

        assertThrows(IllegalArgumentException.class, () -> tree.inRegion(null, ok));
        assertThrows(IllegalArgumentException.class, () -> tree.inRegion(ok, null));
        assertThrows(IllegalArgumentException.class, () -> tree.inRegion(new double[]{0, 0}, ok));
        assertThrows(IllegalArgumentException.class, () -> tree.inRegion(ok, new double[]{0, 0, 0, 0}));
    }
}
