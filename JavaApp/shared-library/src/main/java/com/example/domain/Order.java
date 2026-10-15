package com.example.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer's purchase order, which may contain multiple items.
 */
public class Order {
    private String orderId;
    private String customerId;
    private LocalDateTime deliveryTime;
    private List<OrderItem> items;

    /**
     * Constructs a new Order instance.
     *
     * @param orderId      The unique identifier of the order.
     * @param customerId   The unique identifier of the customer.
     * @param deliveryTime The requested deadline for the delivery.
     */
    public Order(String orderId, String customerId, LocalDateTime deliveryTime) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.deliveryTime = deliveryTime;
        this.items = new ArrayList<>();
    }

    /** @return The unique identifier of the order. */
    public String getOrderId() { return orderId; }

    /** @return The unique identifier of the customer. */
    public String getCustomerId() { return customerId; }

    /** @return The delivery deadline for this order. */
    public LocalDateTime getDeliveryTime() { return deliveryTime; }

    /** @return The list of items included in this order. */
    public List<OrderItem> getItems() { return items; }

    /**
     * Adds a new item to this order.
     *
     * @param item The OrderItem to be added.
     */
    public void addItem(OrderItem item) {
        this.items.add(item);
    }

    @Override
    public String toString() {
        return "Order{orderId='" + orderId + "', customerId='" + customerId + "', items=" + items.size() + "}";
    }
}