package com.example.export;

import java.time.LocalDateTime;

/**
 * A processed order found in the range, shown before the export is confirmed (USLP18 AC2).
 *
 * @param orderId      id of the order, for example "O0012"
 * @param deliveryTime delivery time chosen by the customer
 * @param customerName name of the customer
 * @param robots       number of robots (sub-orders) of the order
 */
public record ExportOrder(String orderId, LocalDateTime deliveryTime, String customerName, int robots) {
}