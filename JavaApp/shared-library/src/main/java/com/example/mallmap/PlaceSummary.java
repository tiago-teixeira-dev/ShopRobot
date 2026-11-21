package com.example.mallmap;

import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

/**
 * Summary of the imported places, level by level, with the totals per type and per category (USLP07, AC5).
 *
 * <p>Each place is counted once, on its main level (the lowest one), so the totals of the levels
 * add up to the number of imported places. The levels, types and categories are kept in order
 * (sorted maps), so the summary is always shown in the same order.</p>
 */
public class PlaceSummary {

    /** For each level, the number of places per type. */
    private final SortedMap<Double, SortedMap<String, Integer>> types = new TreeMap<>();

    /** For each level, the number of places per category. */
    private final SortedMap<Double, SortedMap<String, Integer>> categories = new TreeMap<>();

    private PlaceSummary() {
    }

    /**
     * Builds the summary of the given places.
     *
     * @param places the imported places
     * @return the summary
     */
    public static PlaceSummary of(List<MallPlace> places) {
        PlaceSummary summary = new PlaceSummary();
        for (MallPlace place : places) {
            add(summary.types, place, MallPlace::type);
            add(summary.categories, place, MallPlace::category);
        }
        return summary;
    }

    /** Adds one to the count of the type or category of the place, on its main level. */
    private static void add(SortedMap<Double, SortedMap<String, Integer>> counts, MallPlace place,
                            Function<MallPlace, String> key) {
        counts.computeIfAbsent(place.mainLevel(), level -> new TreeMap<>())
                .merge(key.apply(place), 1, Integer::sum);
    }

    /** @return the levels with at least one place, in ascending order */
    public SortedSet<Double> levels() {
        return new TreeSet<>(types.keySet());
    }

    /**
     * @param level a level
     * @return the number of places of each type on that level, by type name; empty if the level has no places
     */
    public SortedMap<String, Integer> byType(double level) {
        return Collections.unmodifiableSortedMap(types.getOrDefault(level, new TreeMap<>()));
    }

    /**
     * @param level a level
     * @return the number of places of each category on that level, by category name; empty if the level has no places
     */
    public SortedMap<String, Integer> byCategory(double level) {
        return Collections.unmodifiableSortedMap(categories.getOrDefault(level, new TreeMap<>()));
    }

    /**
     * @param level a level
     * @return the number of places on that level
     */
    public int total(double level) {
        int total = 0;
        for (int count : byType(level).values()) {
            total += count;
        }
        return total;
    }

    /** @return the number of places of every level */
    public int total() {
        int total = 0;
        for (double level : types.keySet()) {
            total += total(level);
        }
        return total;
    }
}
