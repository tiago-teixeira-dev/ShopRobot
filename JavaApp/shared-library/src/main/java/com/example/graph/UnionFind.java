package com.example.graph;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Disjoint sets (Union-Find) with path compression and union by size, used by Kruskal (USEI14, D2).
 */
public final class UnionFind<V> {

    private final Map<V, V> parent = new HashMap<>();
    private final Map<V, Integer> size = new HashMap<>();
    private int count;

    public UnionFind(Collection<V> elements) {
        for (V element : elements) {
            if (parent.putIfAbsent(element, element) == null) {
                size.put(element, 1);
                count++;
            }
        }
    }

    /**
     * Returns the representative (root) of the set of an element and points every element on the way straight at
     * it (path compression), without recursion. Complexity: almost O(1) amortised (inverse Ackermann).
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
     * Joins the sets of two elements, hanging the smaller set under the larger one (union by size); returns false
     * if they were already in the same set. Complexity: almost O(1) amortised (two finds).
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
        V small = big == rootA ? rootB : rootA;
        parent.put(small, big);
        size.put(big, sizeA + sizeB);
        size.remove(small);
        count--;
        return true;
    }

    /** Returns the number of sets. Complexity: O(1). */
    public int count() {
        return count;
    }

    /** Throws IllegalArgumentException if the element was not given to the constructor. Complexity: O(1). */
    private void checkKnown(V element) {
        if (!parent.containsKey(element)) {
            throw new IllegalArgumentException("Element not in the structure: " + element);
        }
    }
}
