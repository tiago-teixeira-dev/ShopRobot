package com.example.graph;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** USEI14 (#381): the disjoint sets used by Kruskal (D2). */
class UnionFindTest {

    @Test
    @DisplayName("Given new elements, when created, then each element is a set of its own")
    void givenNewElements_whenCreated_thenEachElementIsItsOwnSet() {
        UnionFind<String> uf = new UnionFind<>(List.of("A", "B", "C"));

        assertEquals("A", uf.find("A"));
        assertEquals("B", uf.find("B"));
        assertEquals("C", uf.find("C"));
        assertEquals(3, uf.count());
    }

    @Test
    @DisplayName("Given two separate elements, when joined, then they are in the same set and the others are not")
    void givenTwoSeparateElements_whenUnion_thenSameSet() {
        UnionFind<String> uf = new UnionFind<>(List.of("A", "B", "C"));

        assertTrue(uf.union("A", "B"));

        assertEquals(uf.find("A"), uf.find("B"));
        assertNotEquals(uf.find("A"), uf.find("C"));
        assertEquals(2, uf.count());
    }

    @Test
    @DisplayName("Given elements already together, when joined again, then false and nothing changes")
    void givenElementsAlreadyTogether_whenUnion_thenFalseAndCountUnchanged() {
        UnionFind<String> uf = new UnionFind<>(List.of("A", "B", "C"));
        uf.union("A", "B");
        uf.union("B", "C");

        assertFalse(uf.union("A", "C"), "A and C are joined through B");
        assertFalse(uf.union("A", "A"));
        assertEquals(1, uf.count());
    }

    @Test
    @DisplayName("Given n elements, when each union joins two sets, then the count goes down by one each time")
    void givenNElements_whenUnionsSucceed_thenCountDecreasesByOne() {
        UnionFind<Integer> uf = new UnionFind<>(List.of(1, 2, 3, 4, 5));

        for (int i = 1; i < 5; i++) {
            assertTrue(uf.union(i, i + 1));
            assertEquals(5 - i, uf.count());
        }
    }

    @Test
    @DisplayName("Given no elements, when created, then there is no set")
    void givenNoElements_whenCreated_thenCountIsZero() {
        assertEquals(0, new UnionFind<String>(List.of()).count());
    }

    @Test
    @DisplayName("Given a repeated element, when created, then it is counted once")
    void givenRepeatedElements_whenCreated_thenEachIsCountedOnce() {
        assertEquals(2, new UnionFind<>(List.of("A", "A", "B")).count());
    }

    @Test
    @DisplayName("Given an element not in the structure, when find or union, then it is refused")
    void givenUnknownElement_whenFindOrUnion_thenIllegalArgument() {
        UnionFind<String> uf = new UnionFind<>(List.of("A"));

        assertThrows(IllegalArgumentException.class, () -> uf.find("Z"));
        assertThrows(IllegalArgumentException.class, () -> uf.union("A", "Z"));
    }

    @Test
    @DisplayName("Given 200 000 elements, when all joined in a chain, then they are one set with one representative")
    void givenManyElements_whenAllJoinedInAChain_thenOneSet() {
        int n = 200_000;
        List<Integer> elements = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            elements.add(i);
        }
        UnionFind<Integer> uf = new UnionFind<>(elements);

        for (int i = 0; i < n - 1; i++) {
            uf.union(i, i + 1);
        }

        assertEquals(1, uf.count());
        Integer root = uf.find(0);
        assertEquals(root, uf.find(n / 2));
        assertEquals(root, uf.find(n - 1));
    }
}
