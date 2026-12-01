package com.example.delivery;

/**
 * Thrown when an order cannot be fulfilled; the message is the reason told to the customer (USLP17 AC8, D13).
 *
 * <p>It is not a programming error: the service catches it and cancels the order with this reason.</p>
 */
public class OrderRejectedException extends RuntimeException {

    /**
     * Creates the exception with the reason of the cancellation.
     *
     * @param reason the reason, for example "There is not enough stock of Milk 1L."
     */
    public OrderRejectedException(String reason) {
        super(reason);
    }
}