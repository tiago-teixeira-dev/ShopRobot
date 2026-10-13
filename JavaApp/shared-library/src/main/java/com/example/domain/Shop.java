package com.example.domain;

/**
 * A shop that joined the ShopRobot solution, located in an {@link Area}.
 */
public class Shop {

    private final int shopId;
    private final String name;
    private final String description;
    private final boolean active;
    private final Area area;

    /**
     * Creates a new shop.
     *
     * @param shopId the shop identifier
     * @param name the shop name, must not be null or blank
     * @param description the optional description of the shop, may be null
     * @param active whether the shop is available in the application
     * @param area the area where the shop is located, must not be null
     * @throws IllegalArgumentException if the name is null or blank,
     *                                  or if the area is null
     */
    public Shop(int shopId, String name, String description, boolean active, Area area) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Shop name must not be empty");
        }
        if (area == null) {
            throw new IllegalArgumentException("Shop must be in an area");
        }
        this.shopId = shopId;
        this.name = name;
        this.description = description;
        this.active = active;
        this.area = area;
    }

    /**
     * Returns the identifier of this shop.
     *
     * @return the shop identifier
     */
    public int getShopId() {
        return shopId;
    }

    /**
     * Returns the name of this shop.
     *
     * @return the shop name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description of this shop.
     *
     * @return the shop description, or null if no description was provided
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns whether this shop is active.
     *
     * @return true if the shop is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns the area where this shop is located.
     *
     * @return the shop area
     */
    public Area getArea() {
        return area;
    }
}