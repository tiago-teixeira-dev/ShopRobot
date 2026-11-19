package com.example.indoor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Balanced 3D tree (KD-Tree, axes x, y, z) of the establishments of the shopping location (USEI09).
 *
 * <p>It holds one point per establishment and per level (D2, D3), in metres, and <b>one node per
 * distinct coordinate</b> (x, y, z): the establishments at the same coordinate share a node (D10).
 * It has no type filter, so USEI10 can reuse it for the nearest search. The node at depth d
 * splits by the axis {@code d % 3}: x at the root, then y, then z, then x again.</p>
 *
 * <p>The build is balanced (D7): at each node the coordinates are sorted by the axis of the node
 * and the middle one ({@code d / 2}) becomes the node. The two sides get {@code d / 2} and
 * {@code d - d / 2 - 1} coordinates, which differ by at most one, so the height is the smallest
 * possible, about log2 d. Equal values on the axis can end on both sides of a node (D11).</p>
 */
public class IndoorKdTree {

    /**
     * Number of axes: x, y and z.
     */
    private static final int AXES = 3;

    /**
     * Order of the points used to group them by coordinate: x, y, z, then the id of the place.
     */
    private static final Comparator<IndoorPoint> BY_COORDINATE_THEN_ID =
            Comparator.comparingDouble(IndoorPoint::x)
                    .thenComparingDouble(IndoorPoint::y)
                    .thenComparingDouble(IndoorPoint::z)
                    .thenComparing(p -> p.feature().getId());

    /**
     * One node of the tree: one coordinate, every point at it (sorted by id) and the splitting axis.
     */
    private static final class Node {
        private final List<IndoorPoint> points;
        private int axis;
        private Node left;
        private Node right;

        private Node(List<IndoorPoint> points) {
            this.points = points;
        }

        /**
         * @return the coordinate of the node on one axis (every point of the node has the same)
         */
        private double coordinate(int axis) {
            return points.get(0).coordinate(axis);
        }
    }

    private final Node root;
    private final int size;
    private final int nodeCount;
    /**
     * Nodes visited by the last region search (to show that branches are skipped).
     */
    private int visitedNodes;

    private IndoorKdTree(Node root, int size, int nodeCount) {
        this.root = root;
        this.size = size;
        this.nodeCount = nodeCount;
    }

    /**
     * Builds a balanced tree with one point per establishment and per level, and one node per
     * distinct coordinate.
     *
     * @param places     the places read from the map; only establishments are indexed
     * @param projection the conversion of longitude and latitude to metres
     * @return the tree
     * @throws IllegalArgumentException if the places or the projection are null
     */
    public static IndoorKdTree build(List<IndoorFeature> places, LocalProjection projection) {
        if (places == null) {
            throw new IllegalArgumentException("The list of places cannot be null.");
        }
        if (projection == null) {
            throw new IllegalArgumentException("The projection cannot be null.");
        }
        List<IndoorPoint> points = new ArrayList<>();
        for (IndoorFeature place : places) {
            if (place.isEstablishment()) {                                 // D2
                double x = projection.x(place.getLocation().longitude());
                double y = projection.y(place.getLocation().latitude());
                for (double level : place.getLevels()) {                   // D3: one point per level
                    points.add(new IndoorPoint(x, y, IndoorFeature.altitudeAt(level), place));
                }
            }
        }
        List<Node> nodes = groupByCoordinate(points);
        return new IndoorKdTree(build(nodes, 0, nodes.size(), 0), points.size(), nodes.size());
    }

    /**
     * Sorts the points once by (x, y, z, id) and joins the consecutive points with the same
     * coordinate in one node (D10). The points of a node stay sorted by id.
     */
    private static List<Node> groupByCoordinate(List<IndoorPoint> points) {
        points.sort(BY_COORDINATE_THEN_ID);
        List<Node> nodes = new ArrayList<>();
        List<IndoorPoint> group = new ArrayList<>();
        for (IndoorPoint point : points) {
            if (!group.isEmpty() && !sameCoordinate(group.get(0), point)) {
                nodes.add(new Node(group));
                group = new ArrayList<>();
            }
            group.add(point);
        }
        if (!group.isEmpty()) {
            nodes.add(new Node(group));
        }
        return nodes;
    }

    private static boolean sameCoordinate(IndoorPoint a, IndoorPoint b) {
        return a.x() == b.x() && a.y() == b.y() && a.z() == b.z();
    }

    /**
     * Builds the subtree of the nodes in positions [from, to) of the list (D7).
     * It sorts only that part of the list, by the axis of the depth.
     */
    private static Node build(List<Node> nodes, int from, int to, int depth) {
        if (from >= to) {
            return null;
        }
        int axis = depth % AXES;
        nodes.subList(from, to).sort(byAxis(axis));
        int middle = from + (to - from) / 2;
        Node node = nodes.get(middle);
        node.axis = axis;
        node.left = build(nodes, from, middle, depth + 1);
        node.right = build(nodes, middle + 1, to, depth + 1);
        return node;
    }

    /**
     * Order by one axis, then by the two other axes (in the order x, y, z after it). The
     * coordinates of the nodes are all different, so this is a total order and the tree is the
     * same whatever the order of the input.
     */
    private static Comparator<Node> byAxis(int axis) {
        return Comparator.comparingDouble((Node n) -> n.coordinate(axis))
                .thenComparingDouble(n -> n.coordinate((axis + 1) % AXES))
                .thenComparingDouble(n -> n.coordinate((axis + 2) % AXES));
    }

    /**
     * @return the number of points in the tree: one per establishment and per level
     */
    public int size() {
        return size;
    }

    /**
     * @return the number of nodes of the tree: one per distinct coordinate (x, y, z)
     */
    public int nodeCount() {
        return nodeCount;
    }

    /**
     * @return the height of the tree in nodes: 0 when empty, 1 with a single node
     */
    public int height() {
        return height(root);
    }

    private static int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    /**
     * @return true if, at every node, the heights of the two subtrees differ by at most one
     */
    public boolean isBalanced() {
        return checkedHeight(root) >= 0;
    }

    /**
     * Height of a subtree, or -1 as soon as a subtree is unbalanced, so each node is visited once.
     */
    private static int checkedHeight(Node node) {
        if (node == null) {
            return 0;
        }
        int left = checkedHeight(node.left);
        if (left < 0) {
            return -1;
        }
        int right = checkedHeight(node.right);
        if (right < 0 || Math.abs(left - right) > 1) {
            return -1;
        }
        return 1 + Math.max(left, right);
    }

    /**
     * @return every point of the tree, node by node in-order (left, node, right)
     */
    List<IndoorPoint> points() {
        List<IndoorPoint> points = new ArrayList<>(size);
        inOrder(root, points);
        return points;
    }

    private static void inOrder(Node node, List<IndoorPoint> points) {
        if (node != null) {
            inOrder(node.left, points);
            points.addAll(node.points);
            inOrder(node.right, points);
        }
    }

    /**
     * Finds the points inside a box, limits included (D8). It skips every branch that cannot
     * have a point inside the box.
     *
     * @param min lowest x, y and z of the box, in metres
     * @param max highest x, y and z of the box, in metres
     * @return the points inside the box, in no particular order; empty if none
     * @throws IllegalArgumentException if a corner is null or does not have 3 values
     */
    public List<IndoorPoint> inRegion(double[] min, double[] max) {
        if (min == null || max == null || min.length != AXES || max.length != AXES) {
            throw new IllegalArgumentException("The box needs a min and a max corner with 3 values (x, y, z).");
        }
        List<IndoorPoint> found = new ArrayList<>();
        visitedNodes = 0;
        inRegion(root, min, max, found);
        return found;
    }

    private void inRegion(Node node, double[] min, double[] max, List<IndoorPoint> found) {
        if (node == null) {
            return;
        }
        visitedNodes++;
        if (isInside(node, min, max)) {
            found.addAll(node.points);
        }
        double value = node.coordinate(node.axis);
        // <= and >=, not < and >: equal values can be on both sides of the node (D11), and the limits count
        if (min[node.axis] <= value) {
            inRegion(node.left, min, max, found);
        }
        if (max[node.axis] >= value) {
            inRegion(node.right, min, max, found);
        }
    }

    /**
     * Finds the nearest points to a target, among the points whose place passes the filter (USEI10).
     *
     * <p>Nearest-neighbour search: go first to the side of the target, then visit the other side
     * only if the splitting plane is closer than the best distance found so far. All the points
     * at the smallest distance are kept (ties, for example places at the same coordinate).</p>
     *
     * <p>Complexity: O(log n) on average when matching places are common; O(n) in the worst case
     * (for example a type that no place has: no branch can be skipped). The tree is not changed (AC6).</p>
     *
     * @param target x, y and z of the target, in metres
     * @param filter which places count
     * @return the points at the smallest distance, sorted by the id of the place; empty if no place passes the filter
     * @throws IllegalArgumentException if the target is null or does not have 3 values, or the filter is null
     */
    public List<IndoorPoint> nearest(double[] target, Predicate<IndoorFeature> filter) {
        if (target == null || target.length != AXES) {
            throw new IllegalArgumentException("The target needs 3 values (x, y, z).");
        }
        if (filter == null) {
            throw new IllegalArgumentException("The filter cannot be null.");
        }
        Best best = new Best();
        visitedNodes = 0;
        nearest(root, target, filter, best);
        best.points.sort(Comparator.comparing(p -> p.feature().getId()));
        return best.points;
    }

    /**
     * The smallest squared distance found so far and the points at that distance.
     */
    private static final class Best {
        private double distance2 = Double.POSITIVE_INFINITY;
        private final List<IndoorPoint> points = new ArrayList<>();
    }

    /**
     * Visits a subtree: checks the points of the node, then the side of the target,
     * then the other side only if it can have a closer point.
     */
    private void nearest(Node node, double[] target, Predicate<IndoorFeature> filter, Best best) {
        if (node == null) {
            return;
        }
        visitedNodes++;
        for (IndoorPoint point : node.points) {
            if (filter.test((point.feature()))) {
                double d2 = squaredDistance(point, target);
                if (d2 < best.distance2) {
                    best.distance2 = d2;
                    best.points.clear();
                    best.points.add(point);
                } else if (d2 == best.distance2) {
                    best.points.add(point);
                }
            }
        }

        double diff = target[node.axis] - node.coordinate(node.axis);
        Node near = diff < 0 ? node.left : node.right;
        Node far = diff < 0 ? node.right : node.left;

        nearest(near, target, filter, best);
        if (diff * diff <= best.distance2) {
            nearest(far, target, filter, best);
        }
    }

    /**
     * Squared 3D distance between a point and the target (the square root is not needed to compare).
     */
    private static double squaredDistance(IndoorPoint point, double[] target) {
        double dx = point.x() - target[0];
        double dy = point.y() - target[1];
        double dz = point.z() - target[2];
        return dx * dx + dy * dy + dz * dz;
    }

    private static boolean isInside(Node node, double[] min, double[] max) {
        for (int axis = 0; axis < AXES; axis++) {
            double c = node.coordinate(axis);
            if (c < min[axis] || c > max[axis]) {
                return false;
            }
        }
        return true;
    }

    /**
     * @return the number of nodes visited by the last region search
     */
    int visitedNodes() {
        return visitedNodes;
    }
}
