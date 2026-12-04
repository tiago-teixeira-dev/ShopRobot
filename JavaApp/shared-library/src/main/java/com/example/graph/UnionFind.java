package com.example.graph;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Disjoint sets (Union-Find) over a fixed set of elements, with path compression and union by size (USEI14, D2).
 *
 * <p>Each element starts in a set of its own. {@link #union(Object, Object)} joins two sets and
 * {@link #find(Object)} gives the representative of the set of an element: two elements are in the same set when
 * they have the same representative. With both optimisations each operation is almost O(1)
 * (inverse Ackermann).</p>
 *
 * <p>Each set is a tree: every element points to a parent and the root is the representative. Union by size hangs
 * the smaller tree under the larger one, so a tree never grows taller than log2(n); path compression makes every
 * element on the way to the root point straight at it.</p>
 *
 * @param <V> type of the elements; they are used as map keys, so they need {@code equals} and {@code hashCode}
 */
public final class UnionFind<V> {

    /** Parent of each element; a root is its own parent. */
    private final Map<V, V> parent = new HashMap<>();

    /** Number of elements of each set, kept only for the roots. */
    private final Map<V, Integer> size = new HashMap<>();

    /** Number of sets. */
    private int count;

    /**
     * Creates one set for each element. Repeated elements are counted once. O(n).
     *
     * @param elements the elements of the structure
     */
    public UnionFind(Collection<V> elements) {
        for (V element : elements) {
            if (parent.putIfAbsent(element, element) == null) {
                size.put(element, 1);
                count++;
            }
        }
    }

    /**
     * The representative of the set of an element. Iterative, in two passes: the first one finds the root, the
     * second one points every element of the path straight at it (path compression). No recursion, so no
     * stack overflow however long the path is.
     *
     * @param element an element of the structure
     * @return the representative of its set
     * @throws IllegalArgumentException if the element is not in the structure
     */
    public V find(V element) {
        checkKnown(element);
        V root = element;
        V up = parent.get(root);
        while (!up.equals(root)) {
            root = up;
            up = parent.get(root);
        }
        V current = element;
        while (!current.equals(root)) {
            V next = parent.get(current);
            parent.put(current, root);
            current = next;
        }
        return root;
    }

    /**
     * Joins the sets of two elements: the root of the smaller set goes under the root of the larger one
     * (union by size).
     *
     * @param a an element of the structure
     * @param b an element of the structure
     * @return true if they were in different sets and were joined; false if they were already together
     * @throws IllegalArgumentException if an element is not in the structure
     */
    public boolean union(V a, V b) {
        V rootA = find(a);
        V rootB = find(b);
        if (rootA.equals(rootB)) {
            return false;
        }
        int sizeA = size.get(rootA);
        int sizeB = size.get(rootB);
        V big = sizeA >= sizeB ? rootA : rootB;
        V small = big == rootA ? rootB : rootA; // same object chosen in the line above, not a value comparison
        parent.put(small, big);
        size.put(big, sizeA + sizeB);
        size.remove(small);
        count--;
        return true;
    }

    /** Number of sets. */
    public int count() {
        return count;
    }

    /** Refuses an element that was not given to the constructor. */
    private void checkKnown(V element) {
        if (!parent.containsKey(element)) {
            throw new IllegalArgumentException("Element not in the structure: " + element);
        }
    }
}
