package com.example.graph;

import java.util.Collection;

/**
 * Disjoint sets (Union-Find) over a fixed set of elements, with path compression and union by size (USEI14, D2).
 *
 * <p>Each element starts in a set of its own. {@link #union(Object, Object)} joins two sets and
 * {@link #find(Object)} gives the representative of the set of an element: two elements are in the same set when
 * they have the same representative. With both optimisations each operation is almost O(1)
 * (inverse Ackermann).</p>
 *
 * @param <V> type of the elements; they are used as map keys, so they need {@code equals} and {@code hashCode}
 */
public final class UnionFind<V> {

    /**
     * Creates one set for each element. Repeated elements are counted once.
     *
     * @param elements the elements of the structure
     */
    public UnionFind(Collection<V> elements) {
        throw new UnsupportedOperationException("Implemented in #382");
    }

    /**
     * The representative of the set of an element.
     *
     * @param element an element of the structure
     * @return the representative of its set
     * @throws IllegalArgumentException if the element is not in the structure
     */
    public V find(V element) {
        throw new UnsupportedOperationException("Implemented in #382");
    }

    /**
     * Joins the sets of two elements.
     *
     * @param a an element of the structure
     * @param b an element of the structure
     * @return true if they were in different sets and were joined; false if they were already together
     * @throws IllegalArgumentException if an element is not in the structure
     */
    public boolean union(V a, V b) {
        throw new UnsupportedOperationException("Implemented in #382");
    }

    /** Number of sets. */
    public int count() {
        throw new UnsupportedOperationException("Implemented in #382");
    }
}
