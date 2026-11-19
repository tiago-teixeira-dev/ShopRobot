package com.example.indoor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Balanced BST with the number of each amenity and shop type on each floor (USEI08). */
public class FloorCountTree {

    /** Counts every amenity and shop type of every floor of the places of USEI06 (AC1, AC2). */
    public static FloorCountTree from(IndoorFeatureTree places) {
        throw new UnsupportedOperationException("USEI08: done in #179 and #180");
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
        throw new UnsupportedOperationException("USEI08: done in #180");
    }

    /** @return true if, at every node, the two subtrees differ in height by at most one */
    public boolean isBalanced() {
        throw new UnsupportedOperationException("USEI08: done in #180");
    }
}
