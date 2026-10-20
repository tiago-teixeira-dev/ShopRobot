package com.example.planning;

import com.example.domain.Order;
import com.example.domain.SubOrder;

import java.util.List;

/**
 * Result of splitting an order into sub-orders (USEI05, phase 1).
 * <p>When the order is splittable it holds at least one sub-order; otherwise the list is empty and
 * the message says why the order cannot be split.</p>
 */
public final class SplitResult {

    private final Order order;
    private final List<SubOrder> subOrders;
    private final String message;

    private SplitResult(Order order, List<SubOrder> subOrders, String message) {
        this.order = order;
        this.subOrders = List.copyOf(subOrders);
        this.message = message;
    }

    /**
     * Creates the result of an order split into sub-orders.
     *
     * @param order     the order
     * @param subOrders the sub-orders, at least one, in id order
     * @return a splittable result
     */
    public static SplitResult split(Order order, List<SubOrder> subOrders) {
        String message = "Order " + order.getOrderId() + " split into " + subOrders.size() + " sub-order(s).";
        return new SplitResult(order, subOrders, message);
    }

    /**
     * Creates the result of an order that cannot be split.
     *
     * @param order  the order
     * @param reason why the order cannot be split
     * @return a not splittable result, without sub-orders
     */
    public static SplitResult notSplittable(Order order, String reason) {
        return new SplitResult(order, List.of(), reason);
    }

    /** @return true if the order was split into at least one sub-order */
    public boolean isSplittable() { return !subOrders.isEmpty(); }

    /** @return the order this result is about */
    public Order getOrder() { return order; }

    /** @return the sub-orders in id order (read-only), empty if the order is not splittable */
    public List<SubOrder> getSubOrders() { return subOrders; }

    /** @return a message describing the result */
    public String getMessage() { return message; }

    /** @return the result message */
    @Override
    public String toString() {
        return message;
    }
}
