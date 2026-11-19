package com.example.indoor;

import java.util.ArrayList;
import java.util.List;

/**
 * Selects the places of an id range from the USEI06 tree and builds the name and type trees with them (USEI07).
 *
 * <p>It is the only class the UI calls: it checks the input and asks the trees. The selected
 * places and the trees hold the same {@link IndoorFeature} objects of USEI06.</p>
 */
public class IndoorFeatureSearch {

    static final String INVALID_RANGE = "Invalid range: the first id is after the second.";

    private final List<IndoorFeature> selected;
    private final IndoorNameTree nameTree;
    private final IndoorTypeTree typeTree;

    private IndoorFeatureSearch(List<IndoorFeature> selected, IndoorNameTree nameTree, IndoorTypeTree typeTree) {
        this.selected = selected;
        this.nameTree = nameTree;
        this.typeTree = typeTree;
    }

    /**
     * Selects the places whose id is in the range and builds both trees with them (AC1, AC2).
     *
     * <p>Complexity: O(log n + k log k + t log t) time and O(k + t) space, n = places of the
     * USEI06 tree, k = places selected, t = entries of the type tree:
     * {@link IndoorFeatureTree#inRange} and the build of both trees.</p>
     *
     * @param places the tree of USEI06
     * @param fromId the first id, included
     * @param toId   the last id, included
     * @return the search over the selected places
     * @throws IllegalArgumentException if an id is missing or {@code fromId} is after {@code toId}
     */
    public static IndoorFeatureSearch select(IndoorFeatureTree places, String fromId, String toId) {
        String from = requireText(fromId, "The first id is required.");
        String to = requireText(toId, "The last id is required.");
        if(from.compareTo(to) > 0) {
            throw new IllegalArgumentException(INVALID_RANGE);
        }
        List<IndoorFeature> selected = places.inRange(from, to);
        return new IndoorFeatureSearch(selected, IndoorNameTree.build(selected), IndoorTypeTree.build(selected));
    }

    /**
     * Checks that the text is not missing and trims it.
     *
     * @param value   the text typed
     * @param message the message of the exception
     * @return the text without spaces at the ends
     * @throws IllegalArgumentException if the text is null or blank
     */
    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    /** @return the selected places, in id order */
    public List<IndoorFeature> getSelected() {
        return new ArrayList<>(selected);
    }

    /**
     * <p>Complexity: O(log k + m), see {@link IndoorNameTree#findByName}.</p>
     *
     * @param name the exact name, case-sensitive
     * @return the selected places with that name (AC3)
     * @throws IllegalArgumentException if the name is blank
     */
    public List<IndoorFeature> findByName(String name) {
        return nameTree.findByName(requireText(name,"The name is required."));
    }

    /**
     * <p>Complexity: O(log k + m), see {@link IndoorNameTree#findByPrefix}.</p>
     *
     * @param prefix the start of the name, case-sensitive
     * @return the selected places whose name starts with the prefix (AC3)
     * @throws IllegalArgumentException if the prefix is blank
     */
    public List<IndoorFeature> findByPrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("The start of the name is required.");
        }
        return nameTree.findByPrefix(prefix);
    }

    /**
     * <p>Complexity: O(log t + m), see {@link IndoorTypeTree#findByType(String)}.</p>
     *
     * @param type the amenity or shop type, in any case
     * @return the selected places of that type on any level (AC4)
     * @throws IllegalArgumentException if the type is blank
     */
    public List<IndoorFeature> findByType(String type) {
        return typeTree.findByType(requireText(type,"The type is required."));
    }

    /**
     * <p>Complexity: O(log t + m), see {@link IndoorTypeTree#findByType(String, double)}.</p>
     *
     * @param type  the amenity or shop type, in any case
     * @param level the level
     * @return the selected places of that type on that level (AC4)
     * @throws IllegalArgumentException if the type is blank
     */
    public List<IndoorFeature> findByType(String type, double level) {

        return typeTree.findByType(requireText(type,"The type is required."), level);
    }
}