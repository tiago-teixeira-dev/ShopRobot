package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;

/**
 * Summary of what an order needs from a robot (USEI04): total weight, total volume and how many
 * of its items need cooling.
 * <p>
 * It is computed once per order, in one pass over its items (O(Io)), so that each robot can then
 * be checked against the order in O(1) instead of going through the items again.
 * </p>
 */
public final class OrderLoad {

    private final double totalWeight;
    private final double totalVolume;
    private final int itemCount;
    private final int coolingItemCount;

    private OrderLoad(double totalWeight, double totalVolume, int itemCount, int coolingItemCount) {
        this.totalWeight = totalWeight;
        this.totalVolume = totalVolume;
        this.itemCount = itemCount;
        this.coolingItemCount = coolingItemCount;
    }

    /**
     * Builds the load of an order in one pass over its items.
     * <p>Time complexity: O(Io).</p>
     *
     * @param order the order
     * @return the load of the order
     * @throws IllegalArgumentException if the order is null or has no items
     */
    public static OrderLoad of(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order must not be null.");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order " + order.getOrderId() + " has no items.");
        }
        double weight = 0.0;
        double volume = 0.0;
        int cooling = 0;
        for (OrderItem item : order.getItems()) {
            weight += item.getWeight();
            volume += item.getVolume();
            if (item.needsCooling()) {
                cooling++;
            }
        }
        return new OrderLoad(weight, volume, order.getItems().size(), cooling);
    }

    /** @return the total weight of the order in kg */
    public double getTotalWeight() { return totalWeight; }

    /** @return the total volume of the order in liters */
    public double getTotalVolume() { return totalVolume; }

    /** @return the number of items in the order */
    public int getItemCount() { return itemCount; }

    /** @return the number of items that need cooling */
    public int getCoolingItemCount() { return coolingItemCount; }

    /** @return true if every item of the order needs cooling */
    public boolean isAllCooling() { return coolingItemCount == itemCount; }

    /** @return true if the order mixes items that need cooling with items that do not */
    public boolean isMixedCooling() { return coolingItemCount > 0 && coolingItemCount < itemCount; }

    /** @return "ALL", "MIXED" or "NONE", describing which items need cooling */
    public String getCoolingDescription() {
        if (isAllCooling()) {
            return "ALL";
        }
        return isMixedCooling() ? "MIXED" : "NONE";
    }
}
