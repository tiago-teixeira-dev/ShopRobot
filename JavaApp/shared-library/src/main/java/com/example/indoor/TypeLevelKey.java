package com.example.indoor;

import java.util.Locale;

/**
 * Key of the type tree (USEI07, D5): the amenity or shop type in lower case, then the level.
 *
 * <p>The keys are ordered by type and, for the same type, by level, so all the levels of one
 * type are next to each other in the tree. A search without level is then a range from
 * (type, lowest level) to (type, highest level).</p>
 *
 * @param type  the amenity or shop type, trimmed and in lower case
 * @param level the level, as normalised by USEI06 (for example 0.0, 1.0, -2.0 or 0.5)
 */
public record TypeLevelKey(String type, double level) implements Comparable<TypeLevelKey> {

    /**
     * Creates the key of a type on a level, without caring about upper or lower case (AC4).
     *
     * <p>Complexity: O(length of the type) for the trim and the lower case.</p>
     *
     * @param type  the amenity or shop type, as written
     * @param level the level
     * @return the key, with the type trimmed and in lower case
     */
    public static TypeLevelKey of(String type, double level) {
        return new TypeLevelKey(type.trim().toLowerCase(Locale.ROOT), level);
    }

    /**
     * Compares the type first and, for the same type, the level.
     *
     * <p>Complexity: O(length of the type); treated as O(1), because the types are short.</p>
     *
     * @param other the other key
     * @return negative, zero or positive, as this key is before, equal to or after the other
     */
    @Override
    public int compareTo(TypeLevelKey other) {
        int byType = type.compareTo(other.type);
        if(byType != 0) {
            return byType;
        }
        return Double.compare(level, other.level);
    }
}