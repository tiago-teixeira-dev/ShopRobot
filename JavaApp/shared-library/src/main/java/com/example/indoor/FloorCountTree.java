package com.example.indoor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Balanced BST with the number of each amenity and shop type on each floor (USEI08). */
public class FloorCountTree {

    /** One node of the tree: a count and its two subtrees. */
    private static final class Node {
        private final FloorCount tally;
        private final Node left;
        private final Node right;

        private Node(FloorCount tally, Node left, Node right) {
            this.tally = tally;
            this.left = left;
            this.right = right;
        }
    }

    private final Node root;
    private final int size;

    private FloorCountTree(Node root, int size) {
        this.root = root;
        this.size = size;
    }

    /** Counts every amenity and shop type of every floor of the places of USEI06 and keeps them in a balanced tree (AC1, AC2). */
    public static FloorCountTree from(IndoorFeatureTree places) {
        List<FloorCount> sortedTallies = countByFloor(places);
        Node top = buildRange(sortedTallies, 0, sortedTallies.size() - 1);
        return new FloorCountTree(top, sortedTallies.size());
    }

    /** One count per floor, category and type of the places of USEI06, by floor (highest first), category and type (AC1). */
    public static List<FloorCount> countByFloor(IndoorFeatureTree places) {
        Map<String, FloorCount> tallyBoard = new HashMap<>();
        for (IndoorFeature spot : places.inOrder()) {
            for (double floor : spot.getLevels()) {
                addOne(tallyBoard, floor, FloorCount.AMENITY, spot.getAmenity());
                addOne(tallyBoard, floor, FloorCount.SHOP, spot.getShop());
            }
        }
        List<FloorCount> sortedTallies = new ArrayList<>(tallyBoard.values());
        Collections.sort(sortedTallies);
        return sortedTallies;
    }

    /** Adds one to the count of that floor, category and type; does nothing when the place has no value there. */
    private static void addOne(Map<String, FloorCount> tallyBoard, double floor, String category, String type) {
        if (type == null) {
            return;
        }
        String slot = floor + "|" + category + "|" + type;
        FloorCount found = tallyBoard.get(slot);
        if (found == null) {
            tallyBoard.put(slot, new FloorCount(floor, category, type, 1));
        } else {
            found.increment();
        }
    }

    /** The middle count of the range is the root; the left half and the right half become its subtrees. */
    private static Node buildRange(List<FloorCount> sortedTallies, int first, int last) {
        if (first > last) {
            return null;
        }
        int middle = (first + last) / 2;
        Node leftSide = buildRange(sortedTallies, first, middle - 1);
        Node rightSide = buildRange(sortedTallies, middle + 1, last);
        return new Node(sortedTallies.get(middle), leftSide, rightSide);
    }

    /** Number of establishments of that type on that floor, or 0 (AC3). */
    public int countOf(double level, String category, String type) {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** All the counts of one floor, by category and type (AC4). */
    public List<FloorCount> floorReport(double level) {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** Total of one category on one floor (AC4). */
    public int categoryTotal(double level, String category) {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** All the counts by floor (highest first), category and type (AC5). */
    public List<FloorCount> inOrder() {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** @return the number of counts in the tree */
    public int size() {
        return size;
    }

    /** @return the height of the tree: 0 when empty, 1 with a single count */
    public int height() {
        return height(root);
    }

    /** Height of a subtree: 1 for the node plus the height of its taller side. */
    private static int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    /** @return true if, at every node, the two subtrees differ in height by at most one */
    public boolean isBalanced() {
        return balancedHeight(root) >= 0;
    }

    /** Height of a subtree if it is balanced, or -1 if some node has sides that differ by more than one. */
    private static int balancedHeight(Node node) {
        if (node == null) {
            return 0;
        }
        int leftHeight = balancedHeight(node.left);
        int rightHeight = balancedHeight(node.right);
        if (leftHeight < 0 || rightHeight < 0 || Math.abs(leftHeight - rightHeight) > 1) {
            return -1;
        }
        return 1 + Math.max(leftHeight, rightHeight);
    }
}
