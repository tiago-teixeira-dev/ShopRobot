package com.example.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A part of an order intended for delivery by one robot (USEI05, see Sub-Order in the glossary).
 * <p>
 * A sub-order is refrigerated or not, and never mixes refrigerated and non-refrigerated items.
 * It keeps its total weight and volume up to date as items are added, so checking if one more
 * item fits takes O(1) instead of going through its items again.
 * </p>
 */
public class SubOrder {

    private final String id;
    private final String orderId;
    private final boolean refrigerated;
    private final List<OrderItem> items;
    private double totalWeight;
    private double totalVolume;

    /**
     * Creates an empty sub-order.
     *
     * @param id           the sub-order id, {@code <orderId>-<n>} (for example {@code O00001-1})
     * @param orderId      the id of the order this sub-order belongs to
     * @param refrigerated true if this sub-order carries only items that need cooling
     * @throws IllegalArgumentException if an id is null or blank
     */
    public SubOrder(String id, String orderId, boolean refrigerated) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Sub-order id must not be empty.");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order id of sub-order " + id + " must not be empty.");
        }
        this.id = id;
        this.orderId = orderId;
        this.refrigerated = refrigerated;
        this.items = new ArrayList<>();
    }

    /**
     * Adds an item and updates the totals.
     * <p>Time complexity: O(1) amortized.</p>
     *
     * @param item the item to add
     * @throws IllegalArgumentException if the item is null, or its need for cooling is not the same as this sub-order's
     */
    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item of sub-order " + id + " must not be null.");
        }
        if (item.needsCooling() != refrigerated) {
            throw new IllegalArgumentException("Item '" + item.getItemName() + "' cannot go in sub-order " + id
                    + ": refrigerated and non-refrigerated items travel apart.");
        }
        items.add(item);
        totalWeight += item.getWeight();
        totalVolume += item.getVolume();
    }

    /**
     * Checks if the item fits in this sub-order without going over the given limits (inclusive).
     * Changes nothing.
     * <p>Time complexity: O(1).</p>
     *
     * @param item      the item
     * @param maxWeight the weight limit in kg
     * @param maxVolume the volume limit in liters
     * @return true if the totals plus the item stay within both limits
     */
    public boolean fits(OrderItem item, double maxWeight, double maxVolume) {
        return totalWeight + item.getWeight() <= maxWeight
                && totalVolume + item.getVolume() <= maxVolume;
    }

    /** @return the sub-order id */
    public String getId() { return id; }

    /** @return the id of the order this sub-order belongs to */
    public String getOrderId() { return orderId; }

    /** @return true if this sub-order carries only items that need cooling */
    public boolean isRefrigerated() { return refrigerated; }

    /** @return the items of this sub-order, read-only */
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }

    /** @return the number of items */
    public int getItemCount() { return items.size(); }

    /** @return the total weight in kg */
    public double getTotalWeight() { return totalWeight; }

    /** @return the total volume in liters */
    public double getTotalVolume() { return totalVolume; }

    /** @return a short description of the sub-order */
    @Override
    public String toString() {
        return "SubOrder{id='" + id + "', refrigerated=" + refrigerated + ", items=" + items.size() + "}";
    }
}
