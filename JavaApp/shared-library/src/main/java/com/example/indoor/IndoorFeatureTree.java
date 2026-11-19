package com.example.indoor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * One balanced binary search tree of the places, ordered by id (USEI06).
 *
 * <p>Each node has one place: the places with a smaller id are in its left subtree and the
 * places with a bigger id in its right subtree. The tree is built once, from the places
 * sorted by id: the middle place is the root, the left half becomes the left subtree and
 * the right half the right subtree, and so on. So the tree is balanced whatever the order
 * of the given list, and a search by id visits at most about log2(n) nodes.</p>
 */
public class IndoorFeatureTree {

    /** One node of the tree: a place and its two subtrees. */
    private static final class Node {
        private final IndoorFeature feature;
        private final Node left;
        private final Node right;

        private Node(IndoorFeature feature, Node left, Node right) {
            this.feature = feature;
            this.left = left;
            this.right = right;
        }
    }

    private final Node root;
    private final int size;

    private IndoorFeatureTree(Node root, int size) {
        this.root = root;
        this.size = size;
    }

    /**
     * Builds a balanced tree with the given places, whatever their order.
     * The given list is not changed.
     *
     * @param features the places, with unique ids
     * @return the tree
     * @throws IllegalArgumentException if two places have the same id
     */
    public static IndoorFeatureTree build(List<IndoorFeature> features) {
        List<IndoorFeature> sorted = new ArrayList<>(features);
        sorted.sort(Comparator.comparing(IndoorFeature::getId));
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i).getId().equals(sorted.get(i - 1).getId())) {
                throw new IllegalArgumentException("Repeated id: " + sorted.get(i).getId());
            }
        }
        return new IndoorFeatureTree(buildBalanced(sorted, 0, sorted.size() - 1), sorted.size());
    }

    /**
     * Builds the subtree of the places from position {@code from} to {@code to}:
     * the middle place is the root, the left half its left subtree, the right half its right one.
     *
     * @param sorted the places sorted by id
     * @param from   first position, included
     * @param to     last position, included
     * @return the root of the subtree, or null if there are no places in that part
     */
    private static Node buildBalanced(List<IndoorFeature> sorted, int from, int to) {
        if (from > to) {
            return null;
        }
        int middle = (from + to) / 2;
        return new Node(sorted.get(middle),
                buildBalanced(sorted, from, middle - 1),
                buildBalanced(sorted, middle + 1, to));
    }

    /**
     * Searches a place by its id: starting at the root, go left when the id is smaller
     * than the node's id and right when it is bigger, until it is found or there is no node.
     *
     * @param id the id to search
     * @return the complete place, or empty if there is no place with that id
     */
    public Optional<IndoorFeature> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        Node node = root;
        while (node != null) {
            int comparison = id.compareTo(node.feature.getId());
            if (comparison == 0) {
                return Optional.of(node.feature);
            }
            node = comparison < 0 ? node.left : node.right;
        }
        return Optional.empty();
    }

    /** @return the number of places in the tree */
    public int size() {
        return size;
    }

    /** @return the height of the tree: 0 when empty, 1 with a single place */
    public int height() {
        return height(root);
    }

    private static int height(Node node) {
        return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    /** @return true if, at every node, the heights of the two subtrees differ by at most one */
    public boolean isBalanced() {
        return balancedHeight(root) >= 0;
    }

    /**
     * Height of a subtree if it is balanced, or -1 if it is not, so each node is visited once.
     *
     * @param node the root of the subtree
     * @return the height, or -1 if some node has subtrees whose heights differ by more than one
     */
    private static int balancedHeight(Node node) {
        if (node == null) {
            return 0;
        }
        int left = balancedHeight(node.left);
        int right = balancedHeight(node.right);
        if (left < 0 || right < 0 || Math.abs(left - right) > 1) {
            return -1;
        }
        return 1 + Math.max(left, right);
    }

    /** @return the places in ascending order of id (in-order traversal) */
    public List<IndoorFeature> inOrder() {
        List<IndoorFeature> result = new ArrayList<>(size);
        inOrder(root, result);
        return result;
    }

    /** Left subtree, then the node, then the right subtree: gives the ids in ascending order. */
    private static void inOrder(Node node, List<IndoorFeature> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.feature);
        inOrder(node.right, result);
    }

    /**
     * The places whose id is between {@code fromId} and {@code toId}, both included, in id order (USEI07, AC1).
     * The subtrees that are completely outside the range are not visited.
     *
     * <p>Complexity: O(log n + k) time and O(k) space, n = places in the tree,
     * k = places in the range.</p>
     *
     * @param fromId the smallest id, included
     * @param toId   the biggest id, included
     * @return the places, in id order; empty if {@code fromId} is after {@code toId}
     */
    public List<IndoorFeature> inRange(String fromId, String toId) {
        List<IndoorFeature> result = new ArrayList<>();
        if(fromId.compareTo(toId) > 0) {
            return result;
        }
        inRange(root, fromId, toId, result);
        return result;
    }

    /** Adds to {@code result}, in id order, the places of the subtree whose id is in the range. */
    private static void inRange(Node node, String fromId, String toId, List<IndoorFeature> result) {
        if(node == null) {
            return;
        }
        int fromComparision = fromId.compareTo(node.feature.getId());
        int toComparision = toId.compareTo(node.feature.getId());

        if(fromComparision < 0) {
            inRange(node.left, fromId, toId, result);
        }
        if(fromComparision <= 0 && toComparision >= 0) {
            result.add(node.feature);
        }
        if(toComparision > 0) {
            inRange(node.right, fromId, toId, result);
        }
    }
}
