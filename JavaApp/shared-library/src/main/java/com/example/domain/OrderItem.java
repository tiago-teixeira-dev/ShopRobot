package com.example.domain;

/**
 * Represents a single item within a customer's purchase order.
 */
public class OrderItem {
    private String itemName;
    private String storeName;
    private double weight;
    private double volume;
    private boolean needsCooling;

    /**
     * Constructs a new OrderItem.
     *
     * @param itemName     The name of the purchased item.
     * @param storeName    The name of the store where the item is bought.
     * @param weight       The weight of the item in kg.
     * @param volume       The volume of the item in liters.
     * @param needsCooling True if the item requires refrigerated transport.
     */
    public OrderItem(String itemName, String storeName, double weight, double volume, boolean needsCooling) {
        this.itemName = itemName;
        this.storeName = storeName;
        this.weight = weight;
        this.volume = volume;
        this.needsCooling = needsCooling;
    }

    /** @return The item's name. */
    public String getItemName() { return itemName; }

    /** @return The store's name. */
    public String getStoreName() { return storeName; }

    /** @return The weight of the item in kg. */
    public double getWeight() { return weight; }

    /** @return The volume of the item in liters. */
    public double getVolume() { return volume; }

    /** @return True if the item needs cooling. */
    public boolean needsCooling() { return needsCooling; }
}