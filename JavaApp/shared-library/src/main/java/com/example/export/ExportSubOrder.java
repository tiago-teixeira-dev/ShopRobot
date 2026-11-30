package com.example.export;

import java.time.LocalDateTime;

/**
 * One row of export-orders-robot.csv (USLP18 AC4): a sub-order of a processed order, with its robot and customer.
 *
 * @param orderId       id of the order, for example "O0012"
 * @param subOrderId    id of the sub-order
 * @param startTime     time the robot leaves its station
 * @param deliveryTime  delivery time chosen by the customer
 * @param robotId       id of the robot, for example "R0002"
 * @param customerName  name of the customer
 * @param customerEmail email of the customer
 */
public record ExportSubOrder(String orderId, int subOrderId, LocalDateTime startTime, LocalDateTime deliveryTime,
                             String robotId, String customerName, String customerEmail) {
}