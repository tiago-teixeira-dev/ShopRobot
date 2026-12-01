package com.example.delivery;

import java.util.List;

/**
 * What one robot carries: the units of each product of a sub-order (USLP17 AC3).
 * A product can be split between robots, so each item keeps its own quantity.
 *
 * @param refrigerated true if this sub-order needs a refrigerated robot
 * @param items        the products and how many units of each
 */
public record SubOrderLoad(boolean refrigerated, List<Item> items) {

    /**
     * Units of one product carried by the robot.
     *
     * @param line     the line of the order
     * @param quantity units of that line in this sub-order
     */
    public record Item(OrderLine line, int quantity) {
    }

    /**
     * Keeps an unchangeable copy of the items.
     */
    public SubOrderLoad {
        items = List.copyOf(items);
    }
}