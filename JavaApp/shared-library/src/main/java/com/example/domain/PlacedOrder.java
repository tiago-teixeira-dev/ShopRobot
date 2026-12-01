package com.example.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * An order created at checkout, in verification and processing (USLP16 AC8).
 *
 * @param orderId      id of the order, for example "O00123"
 * @param deliveryTime delivery time chosen by the customer
 * @param spot         delivery spot of the order
 */
public record PlacedOrder(String orderId, LocalDateTime deliveryTime, DeliverySpot spot) {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Message shown to the customer and sent by email (AC8, AC9).
     *
     * @return the order number, the move to verification and the delivery time with its tolerance
     */
    public String message() {
        String nl = System.lineSeparator();
        return "Order " + orderId + " created." + nl
                + "Your order now moves to verification and processing." + nl
                + "It should be delivered at " + spot.description()
                + " on " + deliveryTime.format(DATE) + " at " + deliveryTime.format(TIME)
                + " (between " + deliveryTime.minusMinutes(CheckoutRules.TOLERANCE_BEFORE_MIN).format(TIME)
                + " and " + deliveryTime.plusMinutes(CheckoutRules.TOLERANCE_AFTER_MIN).format(TIME) + ")." + nl
                + "This estimate will be confirmed when the order is processed.";
    }
}
