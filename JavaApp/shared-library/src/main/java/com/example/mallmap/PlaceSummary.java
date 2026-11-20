package com.example.mallmap;

import java.util.List;
import java.util.SortedMap;
import java.util.SortedSet;

/**
 * Summary of the imported places, level by level, with the totals per type and per category (USLP07, AC5).
 *
 * <p>Each place is counted once, on its main level (the lowest one), so the totals of the levels
 * add up to the number of imported places.</p>
 */
public class PlaceSummary {

    private PlaceSummary() {
    }

    /**
     * Builds the summary of the given places.
     *
     * @param places the imported places
     * @return the summary
     */
    public static PlaceSummary of(List<MallPlace> places) {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }

    /** @return the levels with at least one place, in ascending order */
    public SortedSet<Double> levels() {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }

    /**
     * @param level a level
     * @return the number of places of each type on that level, by type name; empty if the level has no places
     */
    public SortedMap<String, Integer> byType(double level) {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }

    /**
     * @param level a level
     * @return the number of places of each category on that level, by category name; empty if the level has no places
     */
    public SortedMap<String, Integer> byCategory(double level) {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }

    /**
     * @param level a level
     * @return the number of places on that level
     */
    public int total(double level) {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }

    /** @return the number of places of every level */
    public int total() {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }
}
