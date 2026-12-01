package com.example.delivery;

import java.time.LocalDateTime;

/**
 * An order in verification and processing (PENDING), as listed to the System Operator (USLP17 AC1).
 *
 * @param orderId       id of the order, for example "O0012"
 * @param customerName  name of the customer
 * @param customerEmail email of the customer
 * @param createdAt     time of the checkout
 * @param deliveryTime  delivery time chosen by the customer
 * @param spotName      name of the place of the delivery spot
 * @param spot          point of the delivery spot
 */
public record OrderToProcess(String orderId, String customerName, String customerEmail,
                             LocalDateTime createdAt, LocalDateTime deliveryTime,
                             String spotName, MallPoint spot) {
}