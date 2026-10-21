package com.example.planning;

import com.example.domain.Order;
import com.example.domain.SystemData;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Queue of pending purchase orders, always kept sorted by the earliest delivery deadline (USEI03).
 * <p>
 * Data structures (no {@code PriorityQueue} or other heap, Sprint 1 rule):
 * </p>
 * <ul>
 *   <li>{@code queue}: a {@link TreeSet} (red-black tree) ordered by {@link OrderDeadlineComparator}.
 *       It keeps the orders sorted on every insertion and removal, and gives ordered sub-ranges
 *       for the time-window filters.</li>
 *   <li>{@code byId}: a {@link HashMap} from order id to order, to find an order and to reject
 *       duplicates in O(1).</li>
 *   <li>{@code byCustomer}: a {@link HashMap} from customer id to a {@link TreeSet} of that
 *       customer's orders, also sorted by deadline, for the customer filter.</li>
 * </ul>
 * <p>
 * The three structures always hold the same orders: every change goes through {@link #add} or the
 * private {@code unlink} method. Every query returns a new unmodifiable list, so the caller can
 * remove orders from the queue while it goes through a result, without a
 * {@link java.util.ConcurrentModificationException}.
 * </p>
 * <p>
 * An order is <em>processed</em> when it was handled elsewhere (for example assigned to a robot in
 * USEI04 or USEI05); the caller then removes it from this queue with {@link #removeProcessed}.
 * </p>
 * <p>
 * Size parameters used in the complexity notes: O = orders in the queue, Oc = orders of one
 * customer, k = orders returned by a query.
 * </p>
 */
public class PendingOrderQueue {

    private final OrderDeadlineComparator comparator = new OrderDeadlineComparator();
    private final NavigableSet<Order> queue = new TreeSet<>(comparator);
    private final Map<String, Order> byId = new HashMap<>();
    private final Map<String, NavigableSet<Order>> byCustomer = new HashMap<>();

    /**
     * Creates an empty queue.
     */
    public PendingOrderQueue() {
        // empty queue
    }

    /**
     * Creates a queue with all the orders loaded in the system (USEI01).
     * <p>Time complexity: O(O log O).</p>
     *
     * @param systemData the in-memory data with the imported orders
     * @return a queue with every order of {@code systemData}
     * @throws IllegalArgumentException if {@code systemData} is null or an order is not valid
     */
    public static PendingOrderQueue from(SystemData systemData) {
        if (systemData == null) {
            throw new IllegalArgumentException("The system data cannot be null.");
        }
        PendingOrderQueue pending = new PendingOrderQueue();
        pending.addAll(systemData.getOrders().values());
        return pending;
    }

    // ------------------------------------------------------------------ insertion

    /**
     * Adds a pending order. The order goes to its place by deadline (ties by lowest id).
     * <p>Time complexity: O(log O).</p>
     *
     * @param order the order to add
     * @throws IllegalArgumentException if the order is null, has no id, no customer id or no
     *                                  deadline, or if an order with the same id is already in the queue
     */
    public void add(Order order) {
        validate(order);
        if (byId.containsKey(order.getOrderId())) {
            throw new IllegalArgumentException("Order " + order.getOrderId() + " is already in the pending queue.");
        }
        queue.add(order);
        byId.put(order.getOrderId(), order);
        byCustomer.computeIfAbsent(order.getCustomerId(), id -> new TreeSet<>(comparator)).add(order);
    }

    /**
     * Adds several pending orders, one by one.
     * <p>
     * All the orders are checked first; if one is not valid or is a duplicate, nothing is added.
     * Time complexity: O(n log (O + n)) for n new orders.
     * </p>
     *
     * @param orders the orders to add
     * @throws IllegalArgumentException if the collection is null, or an order is not valid or is a duplicate
     */
    public void addAll(Collection<Order> orders) {
        if (orders == null) {
            throw new IllegalArgumentException("The collection of orders cannot be null.");
        }
        Map<String, Order> seen = new HashMap<>();
        for (Order order : orders) {
            validate(order);
            if (byId.containsKey(order.getOrderId()) || seen.put(order.getOrderId(), order) != null) {
                throw new IllegalArgumentException("Order " + order.getOrderId() + " is duplicated.");
            }
        }
        for (Order order : orders) {
            add(order);
        }
    }

    // ------------------------------------------------------------------ ordered queue

    /**
     * Returns the order with the earliest deadline, without removing it.
     * <p>Time complexity: O(log O).</p>
     *
     * @return the next order, or an empty {@code Optional} if the queue is empty
     */
    public Optional<Order> peekNext() {
        return queue.isEmpty() ? Optional.empty() : Optional.of(queue.first());
    }

    /**
     * Removes and returns the order with the earliest deadline.
     * <p>Time complexity: O(log O).</p>
     *
     * @return the removed order, or an empty {@code Optional} if the queue is empty
     */
    public Optional<Order> pollNext() {
        if (queue.isEmpty()) {
            return Optional.empty();
        }
        Order next = queue.first();
        unlink(next);
        return Optional.of(next);
    }

    /**
     * Returns every pending order, earliest deadline first.
     * <p>Time complexity: O(O).</p>
     *
     * @return a new unmodifiable list with all the orders, in queue order
     */
    public List<Order> toList() {
        return snapshot(queue);
    }

    /** @return the number of pending orders. O(1). */
    public int size() {
        return queue.size();
    }

    /** @return {@code true} if there are no pending orders. O(1). */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    // ------------------------------------------------------------------ query

    /**
     * Finds a pending order by its id.
     * <p>Time complexity: O(1).</p>
     *
     * @param orderId the order id
     * @return the order, or an empty {@code Optional} if it is not in the queue
     * @throws IllegalArgumentException if the id is null or blank
     */
    public Optional<Order> find(String orderId) {
        requireText(orderId, "order id");
        return Optional.ofNullable(byId.get(orderId));
    }

    /**
     * Tells if an order is still pending.
     * <p>Time complexity: O(1).</p>
     *
     * @param orderId the order id
     * @return {@code true} if the order is in the queue
     * @throws IllegalArgumentException if the id is null or blank
     */
    public boolean contains(String orderId) {
        requireText(orderId, "order id");
        return byId.containsKey(orderId);
    }

    // ------------------------------------------------------------------ filters

    /**
     * Returns the orders whose deadline is in the window {@code [from, to]} (both limits included),
     * earliest first.
     * <p>Time complexity: O(log O + k).</p>
     *
     * @param from the start of the window (included)
     * @param to   the end of the window (included)
     * @return a new unmodifiable list with the matching orders
     * @throws IllegalArgumentException if a limit is null or {@code from} is after {@code to}
     */
    public List<Order> dueBetween(LocalDateTime from, LocalDateTime to) {
        requireWindow(from, to);
        return snapshot(window(queue, from, to));
    }

    /**
     * Returns the orders due within a time window that starts at a reference instant, for example
     * the orders due within the next hour: {@code dueWithin(now, Duration.ofHours(1))}.
     * <p>
     * The window is {@code [now, now + window]}. Orders already late (deadline before {@code now})
     * are not included; use {@link #dueBefore} to get them. The reference instant is a parameter,
     * not the system clock, so the result can be tested (decision D4).
     * Time complexity: O(log O + k).
     * </p>
     *
     * @param now    the reference instant
     * @param window the length of the window (zero or positive)
     * @return a new unmodifiable list with the matching orders, earliest first
     * @throws IllegalArgumentException if an argument is null or the window is negative
     */
    public List<Order> dueWithin(LocalDateTime now, Duration window) {
        if (now == null || window == null) {
            throw new IllegalArgumentException("The reference instant and the window cannot be null.");
        }
        if (window.isNegative()) {
            throw new IllegalArgumentException("The window cannot be negative: " + window + ".");
        }
        return dueBetween(now, now.plus(window));
    }

    /**
     * Returns the orders whose deadline is at or before a limit (late orders included),
     * earliest first.
     * <p>Time complexity: O(log O + k).</p>
     *
     * @param limit the latest deadline (included)
     * @return a new unmodifiable list with the matching orders
     * @throws IllegalArgumentException if the limit is null
     */
    public List<Order> dueBefore(LocalDateTime limit) {
        if (limit == null) {
            throw new IllegalArgumentException("The limit cannot be null.");
        }
        return snapshot(headUpTo(queue, limit));
    }

    /**
     * Returns the pending orders of one customer, earliest deadline first.
     * <p>Time complexity: O(1 + Oc).</p>
     *
     * @param customerId the customer id
     * @return a new unmodifiable list (empty if the customer has no pending orders)
     * @throws IllegalArgumentException if the customer id is null or blank
     */
    public List<Order> byCustomer(String customerId) {
        requireText(customerId, "customer id");
        NavigableSet<Order> orders = byCustomer.get(customerId);
        return orders == null ? List.of() : snapshot(orders);
    }

    /**
     * Returns the pending orders of one customer whose deadline is in {@code [from, to]},
     * earliest first.
     * <p>Time complexity: O(log Oc + k).</p>
     *
     * @param customerId the customer id
     * @param from       the start of the window (included)
     * @param to         the end of the window (included)
     * @return a new unmodifiable list with the matching orders
     * @throws IllegalArgumentException if an argument is null or blank, or {@code from} is after {@code to}
     */
    public List<Order> byCustomerDueBetween(String customerId, LocalDateTime from, LocalDateTime to) {
        requireText(customerId, "customer id");
        requireWindow(from, to);
        NavigableSet<Order> orders = byCustomer.get(customerId);
        return orders == null ? List.of() : snapshot(window(orders, from, to));
    }

    /**
     * Returns the pending orders that match any criterion, earliest first.
     * <p>Time complexity: O(O) evaluations of the criterion.</p>
     *
     * @param criterion the condition an order must meet
     * @return a new unmodifiable list with the matching orders
     * @throws IllegalArgumentException if the criterion is null
     */
    public List<Order> filter(Predicate<Order> criterion) {
        if (criterion == null) {
            throw new IllegalArgumentException("The criterion cannot be null.");
        }
        List<Order> result = new ArrayList<>();
        for (Order order : queue) {
            if (criterion.test(order)) {
                result.add(order);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // ------------------------------------------------------------------ removal

    /**
     * Removes a processed order from the queue. Removing an order that is not pending (never added,
     * or already removed) changes nothing.
     * <p>Time complexity: O(log O).</p>
     *
     * @param orderId the id of the processed order
     * @return {@code true} if the order was pending and was removed, {@code false} otherwise
     * @throws IllegalArgumentException if the id is null or blank
     */
    public boolean removeProcessed(String orderId) {
        requireText(orderId, "order id");
        Order order = byId.get(orderId);
        if (order == null) {
            return false;
        }
        unlink(order);
        return true;
    }

    /**
     * Removes several processed orders. Ids that are not pending are ignored.
     * <p>Time complexity: O(n log O) for n ids.</p>
     *
     * @param orderIds the ids of the processed orders
     * @return how many orders were removed
     * @throws IllegalArgumentException if the collection is null or has a null or blank id
     */
    public int removeProcessed(Collection<String> orderIds) {
        if (orderIds == null) {
            throw new IllegalArgumentException("The collection of order ids cannot be null.");
        }
        for (String orderId : orderIds) {
            requireText(orderId, "order id");
        }
        int removed = 0;
        for (String orderId : orderIds) {
            if (removeProcessed(orderId)) {
                removed++;
            }
        }
        return removed;
    }

    /**
     * Removes every pending order that matches a criterion (for example, every order of a customer
     * that was processed). The queue is walked with an {@link Iterator} and the orders are removed
     * with {@link Iterator#remove()}, so the walk is never broken.
     * <p>Time complexity: O(O + m log O) for m removed orders.</p>
     *
     * @param criterion the condition of the orders to remove
     * @return how many orders were removed
     * @throws IllegalArgumentException if the criterion is null
     */
    public int removeIf(Predicate<Order> criterion) {
        if (criterion == null) {
            throw new IllegalArgumentException("The criterion cannot be null.");
        }
        int removed = 0;
        Iterator<Order> iterator = queue.iterator();
        while (iterator.hasNext()) {
            Order order = iterator.next();
            if (criterion.test(order)) {
                iterator.remove();
                unlinkFromIndexes(order);
                removed++;
            }
        }
        return removed;
    }

    // ------------------------------------------------------------------ helpers

    /** Removes an order from the three structures. O(log O). */
    private void unlink(Order order) {
        queue.remove(order);
        unlinkFromIndexes(order);
    }

    /** Removes an order from the id and customer indexes. O(log Oc). */
    private void unlinkFromIndexes(Order order) {
        byId.remove(order.getOrderId());
        NavigableSet<Order> customerOrders = byCustomer.get(order.getCustomerId());
        if (customerOrders != null) {
            customerOrders.remove(order);
            if (customerOrders.isEmpty()) {
                byCustomer.remove(order.getCustomerId());
            }
        }
    }

    /**
     * Sub-range of a sorted set with deadline in {@code [from, to]}. The limits are "probe" orders
     * with a {@code null} id, which the comparator puts before every real order with the same
     * deadline. O(log n) to find the range.
     */
    private static NavigableSet<Order> window(NavigableSet<Order> set, LocalDateTime from, LocalDateTime to) {
        NavigableSet<Order> fromStart = set.tailSet(probe(from), true);
        return headUpTo(fromStart, to);
    }

    /** Orders of a sorted set with deadline at or before {@code limit}. O(log n) to find the range. */
    private static NavigableSet<Order> headUpTo(NavigableSet<Order> set, LocalDateTime limit) {
        if (limit.equals(LocalDateTime.MAX)) {
            return set;
        }
        // The first probe after "limit" is limit + 1 ns (the smallest step of LocalDateTime).
        return set.headSet(probe(limit.plusNanos(1)), false);
    }

    private static Order probe(LocalDateTime deadline) {
        return new Order(null, null, deadline);
    }

    private static List<Order> snapshot(Collection<Order> orders) {
        return Collections.unmodifiableList(new ArrayList<>(orders));
    }

    private static void validate(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("The order cannot be null.");
        }
        requireText(order.getOrderId(), "order id");
        requireText(order.getCustomerId(), "customer id of order " + order.getOrderId());
        if (order.getDeliveryTime() == null) {
            throw new IllegalArgumentException("Order " + order.getOrderId() + " has no delivery deadline.");
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("The " + name + " cannot be null or blank.");
        }
    }

    private static void requireWindow(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("The limits of the time window cannot be null.");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start of the window (" + from
                    + ") is after its end (" + to + ").");
        }
    }
}
