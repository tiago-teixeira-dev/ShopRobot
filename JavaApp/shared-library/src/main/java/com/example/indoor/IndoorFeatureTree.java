package com.example.indoor;

import java.util.List;
import java.util.Optional;

/**
 * One balanced binary search tree of the places, ordered by id (USEI06).
 */
public class IndoorFeatureTree {

    /**
     * Builds a balanced tree with the given places, whatever their order.
     *
     * @param features the places, with unique ids
     * @return the tree
     */
    public static IndoorFeatureTree build(List<IndoorFeature> features) {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#167)");
    }

    /**
     * Searches a place by its id.
     *
     * @param id the id to search
     * @return the complete place, or empty if there is no place with that id
     */
    public Optional<IndoorFeature> findById(String id) {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#167)");
    }

    /** @return the number of places in the tree */
    public int size() {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#167)");
    }

    /** @return the height of the tree: 0 when empty, 1 with a single place */
    public int height() {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#167)");
    }

    /** @return true if, at every node, the heights of the two subtrees differ by at most one */
    public boolean isBalanced() {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#167)");
    }

    /** @return the places in ascending order of id (in-order traversal) */
    public List<IndoorFeature> inOrder() {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#167)");
    }
}
