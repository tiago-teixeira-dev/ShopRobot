package com.example.indoor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;

/**
 * Generic balanced binary search tree, built once and then only searched (USEI07).
 *
 * <p>Each node has one key and its value. The keys of the left subtree are smaller and the
 * keys of the right subtree are bigger. The tree is built from the entries sorted by key:
 * the middle entry is the root, the left half becomes the left subtree and the right half
 * the right one, so the height is the minimum, about log2(n). No rotations are needed,
 * because nothing is inserted or removed after the build.</p>
 *
 * <p>Complexity: n = number of keys in the tree, m = number of values returned.</p>
 *
 * @param <K> type of the keys, compared with {@code compareTo}
 * @param <V> type of the values
 */
public class BalancedBst<K extends Comparable<K>, V> {

    /**
     * One node of the tree: a key, its value and the two subtrees.
     */
    private static final class Node<K, V> {
        private final K key;
        private final V value;
        private final Node<K, V> left;
        private final Node<K, V> right;

        private Node(K key, V value, Node<K, V> left, Node<K, V> right) {
            this.key = key;
            this.value = value;
            this.left = left;
            this.right = right;
        }
    }

    private final Node<K, V> root;
    private final int size;

    private BalancedBst(Node<K, V> root, int size) {
        this.root = root;
        this.size = size;
    }

    /**
     * Builds a balanced tree with the given entries.
     *
     * <p>Complexity: O(n) time and O(n) space. The entries are already sorted,
     * so each one becomes one node, once.</p>
     *
     * @param entries the keys and their values, already sorted by key (each key once)
     * @param <K>     type of the keys
     * @param <V>     type of the values
     * @return the tree
     */
    public static <K extends Comparable<K>, V> BalancedBst<K, V> build(SortedMap<K, V> entries) {
        List<K> keys = new ArrayList<>();
        List<V> values = new ArrayList<>();

        for (Map.Entry<K, V> entry : entries.entrySet()) {
            keys.add(entry.getKey());
            values.add(entry.getValue());
        }

        return new BalancedBst<>(buildBalanced(keys, values, 0, keys.size() - 1), keys.size());
    }

    /**
     * Builds the subtree of the entries from position {@code from} to {@code to}:
     * the middle entry is the root, the left half its left subtree, the right half its right one.
     *
     * <p>Complexity: O(to - from + 1) time; recursion depth O(log n).</p>
     *
     * @return the root of the subtree, or null if there are no entries in that part
     */
    private static <K, V> Node<K, V> buildBalanced(List<K> keys, List<V> values, int from, int to) {

        if (from > to) {
            return null;
        }

        int middle = (from + to) / 2;

        return new Node<>(keys.get(middle), values.get(middle),
                buildBalanced(keys, values, from, middle - 1),
                buildBalanced(keys, values, middle + 1, to));
    }

    /**
     * Searches the value of a key: from the root, left when the key is smaller, right when it is bigger.
     *
     * <p>Complexity: O(log n) time, because the height is the minimum; O(1) space (iterative).</p>
     *
     * @param key the key to search
     * @return the value, or empty if the key is not in the tree
     */
    public Optional<V> get(K key) {
        if (key == null) {
            return Optional.empty();
        }

        Node<K, V> node = root;
        while (node != null) {
            int comparison = key.compareTo(node.key);
            if (comparison == 0) {
                return Optional.of(node.value);
            }
            if (comparison < 0) {
                node = node.left;
            } else {
                node = node.right;
            }
        }

        return Optional.empty();
    }

    /**
     * Values of the keys from {@code from} to {@code to}, both included, in key order.
     * The subtrees that are completely outside the range are not visited.
     *
     * <p>Complexity: O(log n + m) time and O(m) space: it goes down at most the height
     * of the tree to the two limits and visits the m keys inside the range.</p>
     *
     * @param from the smallest key, included
     * @param to   the biggest key, included
     * @return the values, in key order; empty if {@code from} is after {@code to}
     */
    public List<V> range(K from, K to) {
        List<V> result = new ArrayList<>();
        if (from.compareTo(to) > 0) {
            return result;
        }

        range(root, from, to, result);
        return result;
    }

    /**
     * Adds to {@code result}, in key order, the values of the subtree whose keys are in the range.
     */
    private void range(Node<K, V> node, K from, K to, List<V> result) {
        if (node == null) {
            return;
        }
        int fromComparisition = from.compareTo(node.key);
        int toComparisition = to.compareTo(node.key);

        if (fromComparisition < 0) {
            range(node.left, from, to, result);
        }
        if (fromComparisition <= 0 && toComparisition >= 0) {
            result.add(node.value);
        }
        if (toComparisition > 0) {
            range(node.right, from, to, result);
        }
    }

    /**
     * <p>Complexity: O(1).</p>
     *
     * @return the number of keys in the tree
     */
    public int size() {
        return size;
    }

    /**
     * <p>Complexity: O(n) time, it visits every node; O(log n) space (recursion).</p>
     *
     * @return the height of the tree: 0 when empty, 1 with one node
     */
    public int height() {
        return height(root);
    }

    private int height(Node<K, V> node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    /**
     * <p>Complexity: O(n) time, each node is visited once; O(log n) space (recursion).</p>
     *
     * @return true if, at every node, the heights of the two subtrees differ by at most one
     */
    public boolean isBalanced() {
        return balancedHeight(root) >= 0;
    }

    /**
     * Height of a subtree if it is balanced, or -1 if it is not, so each node is visited once.
     */
    private int balancedHeight(Node<K, V> node) {
        if (node == null) {
            return 0;
        }
        int left = balancedHeight(node.left);
        int right = balancedHeight(node.right);

        if (left < 0 || right < 0 || Math.abs(left - right) > 1) {
            return -1;
        }
        return 1 + Math.max(left, right);
    }

    /**
     * <p>Complexity: O(n) time and O(n) space.</p>
     *
     * @return every value, in key order (in-order traversal)
     */
    public List<V> inOrder() {
        List<V> result = new ArrayList<>(size);
        inOrder(root, result);
        return result;
    }

    /**
     * Left subtree, then the node, then the right subtree: gives the values in key order.
     */
    private void inOrder(Node<K, V> node, List<V> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }
}