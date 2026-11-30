package com.example.domain;

import java.time.LocalDateTime;

/**
 * Everything the checkout shows before the customer chooses the delivery time (USLP16 AC4, AC5).
 *
 * @param view             the cart with the estimate of the robots (USLP12)
 * @param spot             the delivery spot of the customer (USLP13)
 * @param levelChanges     level changes of the shops and of the spot (A4)
 * @param minutes          estimated delivery time in minutes
 * @param earliestDelivery earliest delivery time the customer can choose
 */
public record CheckoutQuote(CartView view, DeliverySpot spot, int levelChanges, int minutes,
                            LocalDateTime earliestDelivery) {

    /**
     * Total units of the cart.
     *
     * @return the sum of the quantities of the lines
     */
    public int units() {
        return view.lines().stream().mapToInt(CartLine::quantity).sum();
    }
}
