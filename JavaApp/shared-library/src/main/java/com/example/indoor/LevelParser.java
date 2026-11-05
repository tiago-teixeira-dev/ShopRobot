package com.example.indoor;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalises the "level" property of a GeoJSON feature into a sorted list of levels (USEI06).
 *
 * <p>The property may hold a single level ("1", "-2", "0.5"), a semicolon-separated list
 * ("0;1") or an integer range ("0-2", "-1-1"), and lists may mix both ("-2;0-1").
 * Every level is kept once, in ascending order, so the first one is the main level.</p>
 */
public final class LevelParser {

    /** An integer range "from-to", for example "0-2" or "-3--1". */
    private static final Pattern RANGE = Pattern.compile("(-?\\d+)-(-?\\d+)");

    /** A single level, whole or with decimals, for example "1", "-2" or "0.5". */
    private static final Pattern NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?");

    private LevelParser() {
    }

    /**
     * Converts the text of the "level" property into its levels.
     *
     * @param text value of the property, for example "0;1" or "0-2"
     * @return every level, without repetitions, in ascending order (at least one)
     * @throws IllegalArgumentException if the text is missing, empty or not a valid level
     */
    public static List<Double> parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("missing level");
        }
        SortedSet<Double> levels = new TreeSet<>();
        // -1 keeps the empty parts, so "1;" or ";" are rejected instead of ignored
        for (String part : text.split(";", -1)) {
            String value = part.trim();
            Matcher range = RANGE.matcher(value);
            if (range.matches()) {
                int from = Integer.parseInt(range.group(1));
                int to = Integer.parseInt(range.group(2));
                if (from > to) {
                    throw new IllegalArgumentException("invalid level range \"" + value + "\"");
                }
                for (int level = from; level <= to; level++) {
                    levels.add((double) level);
                }
            } else if (NUMBER.matcher(value).matches()) {
                levels.add(Double.parseDouble(value));
            } else {
                throw new IllegalArgumentException("invalid level \"" + text + "\"");
            }
        }
        return new ArrayList<>(levels);
    }
}
