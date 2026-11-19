package com.example.indoor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Search tree of the places by amenity or shop type and level (USEI07, AC2, AC4 and AC5).
 *
 * <p>The key is (type in lower case, level). Each establishment is added once for its amenity
 * and once for its shop, at each of its levels, so a place with both types or on several
 * levels is found by any of them. The lists hold the same {@link IndoorFeature} objects of
 * USEI06: nothing is copied. Places without an amenity and a shop are not in this tree.</p>
 */
public class IndoorTypeTree {

    private final BalancedBst<TypeLevelKey, List<IndoorFeature>> tree;

    private IndoorTypeTree(BalancedBst<TypeLevelKey, List<IndoorFeature>> tree) {
        this.tree = tree;
    }

    /**
     * Adds one entry per (amenity or shop, level) of each establishment and builds the balanced tree (AC2, AC5).
     *
     * <p>Complexity: O(t log t) time and O(t) space, t = entries (type, level) added,
     * at most 2 per level of each place: the {@code TreeMap} groups and sorts the keys,
     * then {@link BalancedBst#build} is O(t).</p>
     *
     * @param features the selected places
     * @return the tree of places by type and level
     */
    public static IndoorTypeTree build(List<IndoorFeature> features) {
        SortedMap<TypeLevelKey, List<IndoorFeature>> byType = new TreeMap<>();
        for(IndoorFeature feature : features) {
            for(Double level : feature.getLevels()) {
                if(feature.getAmenity() != null) {
                    add(byType, TypeLevelKey.of(feature.getAmenity(), level), feature);
                }
                if(feature.getShop() != null) {
                    add(byType, TypeLevelKey.of(feature.getShop(), level), feature);
                }
            }
        }
        return new IndoorTypeTree(BalancedBst.build(byType));
    }

    /**
     * Adds the place to the list of that key, once.
     *
     * <p>Complexity: O(log t) to find the key in the {@code TreeMap}, plus the {@code contains}
     * on the list of that key, which is short (the places of one type on one level).</p>
     */
    private static void add(SortedMap<TypeLevelKey, List<IndoorFeature>> byType, TypeLevelKey key, IndoorFeature feature) {
        List<IndoorFeature> places = byType.computeIfAbsent(key, k -> new ArrayList<>());
        if (!places.contains(feature)) {
            places.add(feature);
        }
    }

    /**
     * Places of that type on any level, without repeated places (AC4, AC5).
     * It is a range from (type, lowest level) to (type, highest level).
     *
     * <p>Complexity: O(log t + m) time and O(m) space, m = places returned:
     * one {@link BalancedBst#range}; the {@code LinkedHashSet} removes the repeated places in O(1) each.</p>
     *
     * @param type the amenity or shop type, in any case
     * @return the places, ordered by level, each one once; empty if none
     */
    public List<IndoorFeature> findByType(String type) {
        if (type == null) {
            return new ArrayList<>();
        }
        TypeLevelKey from = TypeLevelKey.of(type, Double.NEGATIVE_INFINITY);
        TypeLevelKey to = TypeLevelKey.of(type, Double.POSITIVE_INFINITY);

        Set<IndoorFeature> unique = new LinkedHashSet<>();
        List<List<IndoorFeature>> groups = tree.range(from, to);
        for (List<IndoorFeature> group : groups) {
            unique.addAll(group);
        }
        return new ArrayList<>(unique);
    }

    /**
     * Places of that type on that level (AC4).
     *
     * <p>Complexity: O(log t + m) time and O(m) space: {@link BalancedBst#get} of one key
     * and a copy of the list.</p>
     *
     * @param type  the amenity or shop type, in any case
     * @param level the level, for example 0.0 or 1.0
     * @return the places, or an empty list
     */
    public List<IndoorFeature> findByType(String type, double level) {
        if (type == null) {
            return new ArrayList<>();
        }
        Optional<List<IndoorFeature>> found = tree.get(TypeLevelKey.of(type, level));
        if(found.isPresent()) {
            return new ArrayList<>(found.get());
        }
        return new ArrayList<>();
    }

    /** @return the number of different (type, level) keys in the tree */
    public int size() {
        return tree.size();
    }

    /** @return true if the tree is balanced */
    public boolean isBalanced() {
        return tree.isBalanced();
    }
}