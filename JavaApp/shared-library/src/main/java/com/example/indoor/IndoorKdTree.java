package com.example.indoor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Balanced 3D tree (KD-Tree, axes x, y, z) of the establishments of the shopping location (USEI09).
 *
 * <p>It holds one point per establishment and per level (D2, D3), in metres. It has no type
 * filter, so USEI10 can reuse it for the nearest search. The node at depth d splits the
 * points by the axis {@code d % 3}: x at the root, then y, then z, then x again.</p>
 *
 * <p>The build is balanced (D7): at each node the points are sorted by the axis of the node
 * and the middle one ({@code n / 2}) becomes the node. The two sides get {@code n / 2} and
 * {@code n - n / 2 - 1} points, which differ by at most one, so the height is the smallest
 * possible, about log2 n.</p>
 */
public class IndoorKdTree {

    /** Number of axes: x, y and z. */
    private static final int AXES = 3;

    /** One node of the tree: a point and the axis it splits by. */
    private static final class Node {
        private final IndoorPoint point;
        private final int axis;
        private Node left;
        private Node right;

        private Node(IndoorPoint point, int axis) {
            this.point = point;
            this.axis = axis;
        }
    }

    private final Node root;
    private final int size;

    private IndoorKdTree(Node root, int size) {
        this.root = root;
        this.size = size;
    }

    /**
     * Builds a balanced tree with one point per establishment and per level.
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
        return new IndoorKdTree(build(points, 0, points.size(), 0), points.size());
    }

    /**
     * Builds the subtree of the points in positions [from, to) of the list (D7).
     * It sorts only that part of the list, by the axis of the depth.
     */
    private static Node build(List<IndoorPoint> points, int from, int to, int depth) {
        if (from >= to) {
            return null;
        }
        int axis = depth % AXES;
        points.subList(from, to).sort(byAxis(axis));
        int middle = from + (to - from) / 2;
        Node node = new Node(points.get(middle), axis);
        node.left = build(points, from, middle, depth + 1);
        node.right = build(points, middle + 1, to, depth + 1);
        return node;
    }

    /**
     * Order by one axis. Ties are broken by the id of the place and then by z (the points of
     * one place on several levels), so the tree is the same whatever the order of the input.
     */
    private static Comparator<IndoorPoint> byAxis(int axis) {
        return Comparator.comparingDouble((IndoorPoint p) -> p.coordinate(axis))
                .thenComparing(p -> p.feature().getId())
                .thenComparingDouble(IndoorPoint::z);
    }

    /** @return the number of points in the tree */
    public int size() {
        return size;
    }

    /** @return the height of the tree: 0 when empty, 1 with a single point */
    public int height() {
        return height(root);
    }

    private static int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    /** @return true if, at every node, the heights of the two subtrees differ by at most one */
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

    /** @return every point of the tree, in-order (left, node, right) */
    List<IndoorPoint> points() {
        List<IndoorPoint> points = new ArrayList<>(size);
        inOrder(root, points);
        return points;
    }

    private static void inOrder(Node node, List<IndoorPoint> points) {
        if (node != null) {
            inOrder(node.left, points);
            points.add(node.point);
            inOrder(node.right, points);
        }
    }

    /**
     * Finds the points inside a box, limits included.
     *
     * @param min lowest x, y and z of the box, in metres
     * @param max highest x, y and z of the box, in metres
     * @return the points inside the box
     */
    public List<IndoorPoint> inRegion(double[] min, double[] max) {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }

    /** @return the number of nodes visited by the last region search */
    int visitedNodes() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }
}
