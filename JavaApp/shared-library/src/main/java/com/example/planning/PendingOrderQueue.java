package com.example.planning;

import com.example.domain.Order;
import com.example.domain.SystemData;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

/**Queue of pending orders, always sorted by earliest deadline. Uses a TreeSet (no heap) plus two HashMap indexes: by order id and by customer id.*/
public class PendingOrderQueue {

    private final OrderDeadlineComparator comparator = new OrderDeadlineComparator();
    private final NavigableSet<Order> queue = new TreeSet<>(comparator);
    private final Map<String, Order> byId = new HashMap<>();
    private final Map<String, NavigableSet<Order>> byCustomer = new HashMap<>();

    /** Creates an empty queue. */
    public PendingOrderQueue() {
    }

    /** Creates a queue with all the orders loaded in the system. O(O log O). */
    public static PendingOrderQueue from(SystemData systemData) {
        if (systemData == null) {
            throw new IllegalArgumentException("The system data cannot be null.");
        }
        PendingOrderQueue pending = new PendingOrderQueue();
        pending.addAll(systemData.getOrders().values());
        return pending;
    }

    /** Adds an order in its place by deadline; rejects invalid or duplicate orders. O(log O). */
    public void add(Order order) {
        validate(order);
        if (byId.containsKey(order.getOrderId())) {
            throw new IllegalArgumentException("Order " + order.getOrderId() + " is already in the pending queue.");
        }
        queue.add(order);
        byId.put(order.getOrderId(), order);
        byCustomer.computeIfAbsent(order.getCustomerId(), id -> new TreeSet<>(comparator)).add(order);
    }

    /** Adds several orders; if one is invalid or duplicated, none is added. */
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


    /** Returns the order with the earliest deadline, without removing it. O(log O). */
    public Optional<Order> peekNext() {
        return queue.isEmpty() ? Optional.empty() : Optional.of(queue.first());
    }

    /** Removes and returns the order with the earliest deadline. O(log O). */
    public Optional<Order> pollNext() {
        if (queue.isEmpty()) {
            return Optional.empty();
        }
        Order next = queue.first();
        unlink(next);
        return Optional.of(next);
    }

    /** Returns all pending orders, earliest first (read-only copy). O(O). */
    public List<Order> toList() {
        return snapshot(queue);
    }

    /** Returns the number of pending orders. */
    public int size() {
        return queue.size();
    }

    /** Returns true if there are no pending orders. */
    public boolean isEmpty() {
        return queue.isEmpty();
    }



    /** Finds a pending order by id. O(1). */
    public Optional<Order> find(String orderId) {
        requireText(orderId, "order id");
        return Optional.ofNullable(byId.get(orderId));
    }

    /** Tells if an order is still pending. O(1). */
    public boolean contains(String orderId) {
        requireText(orderId, "order id");
        return byId.containsKey(orderId);
    }



    /** Returns the orders with deadline in [from, to], both included. O(log O + k). */
    public List<Order> dueBetween(LocalDateTime from, LocalDateTime to) {
        requireWindow(from, to);
        return snapshot(window(queue, from, to));
    }

    /** Returns the orders due in [now, now + window], e.g. the next hour (late orders not included). */
    public List<Order> dueWithin(LocalDateTime now, Duration window) {
        if (now == null || window == null) {
            throw new IllegalArgumentException("The reference instant and the window cannot be null.");
        }
        if (window.isNegative()) {
            throw new IllegalArgumentException("The window cannot be negative: " + window + ".");
        }
        return dueBetween(now, now.plus(window));
    }

    /** Returns the orders due up to the limit, late orders included. O(log O + k). */
    public List<Order> dueBefore(LocalDateTime limit) {
        if (limit == null) {
            throw new IllegalArgumentException("The limit cannot be null.");
        }
        return snapshot(headUpTo(queue, limit));
    }

    /** Tells if an order is overdue: deadline before now (an order due exactly now is not late yet). O(1). */
    public static boolean isOverdue(Order order, LocalDateTime now) {
        if (order == null || now == null) {
            throw new IllegalArgumentException("The order and the reference instant cannot be null.");
        }
        return order.getDeliveryTime().isBefore(now);
    }

    /** Returns the overdue orders (deadline before now), earliest first; they stay in the queue. O(log O + k). */
    public List<Order> overdue(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("The reference instant cannot be null.");
        }
        return snapshot(queue.headSet(probe(now), false));
    }

    /** Lists all pending orders, earliest first, one line each; overdue orders are marked OVERDUE. O(O). */
    public List<String> listing(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("The reference instant cannot be null.");
        }
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<String> lines = new ArrayList<>();
        for (Order order : queue) {
            lines.add(order.getOrderId() + " | " + order.getCustomerId() + " | "
                    + order.getDeliveryTime().format(format) + " | "
                    + (isOverdue(order, now) ? "OVERDUE" : "ON TIME"));
        }
        return Collections.unmodifiableList(lines);
    }

    /** Returns the pending orders of one customer, earliest first. O(1 + Oc). */
    public List<Order> byCustomer(String customerId) {
        requireText(customerId, "customer id");
        NavigableSet<Order> orders = byCustomer.get(customerId);
        return orders == null ? List.of() : snapshot(orders);
    }

    /** Returns the orders of one customer with deadline in [from, to]. O(log Oc + k). */
    public List<Order> byCustomerDueBetween(String customerId, LocalDateTime from, LocalDateTime to) {
        requireText(customerId, "customer id");
        requireWindow(from, to);
        NavigableSet<Order> orders = byCustomer.get(customerId);
        return orders == null ? List.of() : snapshot(window(orders, from, to));
    }

    /** Returns the orders that match any criterion (linear scan). O(O). */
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



    /** Removes a processed order; returns false and changes nothing if it is not pending. O(log O). */
    public boolean removeProcessed(String orderId) {
        requireText(orderId, "order id");
        Order order = byId.get(orderId);
        if (order == null) {
            return false;
        }
        unlink(order);
        return true;
    }

    /** Removes the order after a successful single-robot assignment (USEI04); a failed one keeps it pending. O(log O). */
    public boolean confirmAssigned(AssignmentResult result) {
        if (result == null) {
            throw new IllegalArgumentException("The assignment result cannot be null.");
        }
        return result.isFeasible() && removeProcessed(result.getOrder().getOrderId());
    }

    /** Removes the order after all its sub-orders got a robot (USEI05); otherwise it stays pending. O(log O). */
    public boolean confirmAssigned(MultiRobotPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("The assignment plan cannot be null.");
        }
        return plan.isAssigned() && removeProcessed(plan.getOrder().getOrderId());
    }

    /** Removes several processed orders and returns how many were removed. */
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

    /** Removes every order that matches the criterion, safely with Iterator.remove(). */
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



    /** Removes an order from the three structures. */
    private void unlink(Order order) {
        queue.remove(order);
        unlinkFromIndexes(order);
    }

    /** Removes an order from the id and customer indexes. */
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

    /** Orders of a sorted set with deadline in [from, to]. */
    private static NavigableSet<Order> window(NavigableSet<Order> set, LocalDateTime from, LocalDateTime to) {
        NavigableSet<Order> fromStart = set.tailSet(probe(from), true);
        return headUpTo(fromStart, to);
    }

    /** Orders of a sorted set with deadline up to the limit. */
    private static NavigableSet<Order> headUpTo(NavigableSet<Order> set, LocalDateTime limit) {
        if (limit.equals(LocalDateTime.MAX)) {
            return set;
        }
        // limit + 1 ns so orders due exactly at the limit are included
        return set.headSet(probe(limit.plusNanos(1)), false);
    }

    /** Fake order used only as a search limit (null id comes first). */
    private static Order probe(LocalDateTime deadline) {
        return new Order(null, null, deadline);
    }

    /** Read-only copy, so callers can remove orders while iterating. */
    private static List<Order> snapshot(Collection<Order> orders) {
        return Collections.unmodifiableList(new ArrayList<>(orders));
    }

    /** Checks that the order has an id, a customer id and a deadline. */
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

    /** Checks that a text is not null or blank. */
    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("The " + name + " cannot be null or blank.");
        }
    }

    /** Checks that the window limits are not null and from is not after to. */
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
