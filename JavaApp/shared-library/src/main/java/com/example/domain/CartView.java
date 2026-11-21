package com.example.domain;

import java.util.List;

/**
 * Everything the cart screen shows (USLP12): the lines, the totals, the estimate of the robots
 * and the estimated delivery time.
 *
 * @param lines           the lines of the cart, ordered by shop name and product code
 * @param shopLevels      the shops of the cart, with their level
 * @param totals          price, weight and volume of the cart
 * @param robots          estimate of the robots, and whether the order can be accepted
 * @param shopsVisited    number of distinct shops of the cart
 * @param levelChanges    number of level changes of the route
 * @param deliveryMinutes estimated delivery time, in minutes
 */
public record CartView(List<CartLine> lines, List<CartShopLevel> shopLevels, CartTotals totals,
                       RobotEstimate robots, int shopsVisited, int levelChanges, int deliveryMinutes) {

    /**
     * Returns the view of a cart with no lines: no estimate and no time.
     *
     * @return the empty view
     */
    public static CartView empty() {
        return new CartView(List.of(), List.of(), CartTotals.empty(), RobotEstimate.none(), 0, 0, 0);
    }

    /**
     * Tells if the cart has no lines.
     *
     * @return true if there is nothing to show
     */
    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
