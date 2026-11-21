package com.example.domain;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Rules of the estimated delivery time of a cart (USLP12, AC6): 60 minutes to prepare the order,
 * 10 minutes per shop visited, 5 minutes per level change and 10 minutes for the delivery (D7).
 *
 * <p>The four values are constants, so a change of the client is a change of one line.
 * Pure business rules, with no access to the database.</p>
 */
public final class DeliveryTimeRules {

    /** Minutes the shops need to prepare the order (also covers the robot reaching the first shop). */
    public static final int PREPARATION_MINUTES = 60;

    /** Minutes for each shop visited. */
    public static final int MINUTES_PER_SHOP = 10;

    /** Minutes for each level change. */
    public static final int MINUTES_PER_LEVEL_CHANGE = 5;

    /** Minutes for the delivery to the customer (the delivery location adds no level change, A5). */
    public static final int DELIVERY_MINUTES = 10;

    private DeliveryTimeRules() {
    }

    /**
     * Counts the level changes of a route that visits the shops from the lowest level to the highest,
     * each level once, starting at the first level at no cost (A4, D8).
     *
     * @param levels the level of each shop visited; a shop without area has a null level
     * @return the number of different levels minus one, never below zero; null levels are not counted
     */
    public static int levelChanges(Collection<BigDecimal> levels) {
        // TreeSet compares with compareTo, so 2 and 2.00 are the same level (BigDecimal.equals would not)
        TreeSet<BigDecimal> distinct = new TreeSet<>();
        levels.stream().filter(Objects::nonNull).forEach(distinct::add);
        return Math.max(0, distinct.size() - 1);
    }

    /**
     * Calculates the estimated delivery time.
     *
     * @param shops        number of shops visited
     * @param levelChanges number of level changes
     * @return the time in minutes
     * @throws IllegalArgumentException if a number is negative
     */
    public static int minutes(int shops, int levelChanges) {
        if (shops < 0 || levelChanges < 0) {
            throw new IllegalArgumentException("The number of shops and of level changes cannot be negative.");
        }
        return PREPARATION_MINUTES + MINUTES_PER_SHOP * shops
                + MINUTES_PER_LEVEL_CHANGE * levelChanges + DELIVERY_MINUTES;
    }
}
