package com.example.indoor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Search tree of the places by name (USEI07, AC2, AC3 and AC5).
 *
 * <p>Each node has one name and the list of places with that name, so several places can
 * share a name. The lists hold the same {@link IndoorFeature} objects of USEI06: nothing is
 * copied. Places without a name are not in this tree.</p>
 */
public class IndoorNameTree {

    /**
     * Character after every other one: every name that starts with a prefix
     * is between {@code prefix} and {@code prefix + LAST_CHAR}.
     */
    private static final char LAST_CHAR = '\uffff';

    private final BalancedBst<String, List<IndoorFeature>> tree;

    private IndoorNameTree(BalancedBst<String, List<IndoorFeature>> tree) {
        this.tree = tree;
    }

    /**
     * Groups the places with a name by their name and builds the balanced tree (AC2).
     *
     * <p>Complexity: O(k log k) time and O(k) space, k = places given: the {@code TreeMap}
     * groups and sorts the names, then {@link BalancedBst#build} is O(k).</p>
     *
     * @param features the selected places
     * @return the tree of places by name
     */
    public static IndoorNameTree build(List<IndoorFeature> features) {
        SortedMap<String, List<IndoorFeature>> byName = new TreeMap<>();
        for(IndoorFeature feature : features) {
            if (feature.getName() == null) {
                continue;
            }
            byName.computeIfAbsent(feature.getName(), k -> new ArrayList<>()).add(feature);
        }
        return new IndoorNameTree(BalancedBst.build(byName));
    }

    /**
     * Places with exactly that name (AC3, AC5).
     *
     * <p>Complexity: O(log k + m) time and O(m) space, m = places returned:
     * {@link BalancedBst#get} and a copy of the list.</p>
     *
     * @param name the name, case-sensitive
     * @return the places with that name, or an empty list
     */
    public List<IndoorFeature> findByName(String name) {
        Optional<List<IndoorFeature>> found = tree.get(name);
        if(found.isPresent()) {
            return new ArrayList<>(found.get());
        }
        return new ArrayList<>();
    }

    /**
     * Places whose name starts with the prefix, in name order (AC3).
     * A prefix is a range: from {@code prefix} to {@code prefix + LAST_CHAR}.
     *
     * <p>Complexity: O(log k + m) time and O(m) space, m = places returned:
     * one {@link BalancedBst#range}.</p>
     *
     * @param prefix the start of the name, case-sensitive
     * @return the matching places, in name order, or an empty list
     */
    public List<IndoorFeature> findByPrefix(String prefix) {
        List<IndoorFeature> result = new ArrayList<>();
        if (prefix == null) {
            return result;
        }
        List<List<IndoorFeature>> groups = tree.range(prefix, prefix + LAST_CHAR);
        for(List<IndoorFeature> group : groups) {
            result.addAll(group);
        }
        return result;
    }

    /** @return the number of different names in the tree */
    public int size() {
        return tree.size();
    }

    /** @return true if the tree is balanced */
    public boolean isBalanced() {
        return tree.isBalanced();
    }
}