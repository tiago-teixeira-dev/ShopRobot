package com.example.export;

import java.time.LocalDateTime;

/**
 * One row of export-route.csv (USLP18 AC5): a stop of the route of a sub-order.
 *
 * @param orderId      id of the order
 * @param subOrderId   id of the sub-order
 * @param stopOrder    position of the stop in the route (1, 2, ...); the delivery is the last one
 * @param locationType "shop", "elevator" or "delivery"
 * @param locationName name of the place
 * @param level        level of the stop
 * @param longitude    longitude of the place
 * @param latitude     latitude of the place
 * @param expectedTime expected time at the stop
 */
public record ExportStop(String orderId, int subOrderId, int stopOrder, String locationType, String locationName,
                         double level, double longitude, double latitude, LocalDateTime expectedTime) {
}