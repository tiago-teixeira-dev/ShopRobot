package com.example.delivery;

import java.time.LocalDateTime;

/**
 * A stop of the route with its expected time and battery (USLP17 AC9).
 *
 * @param stop    the stop of the route
 * @param time    expected arrival time at the stop
 * @param battery estimated battery at the stop, in percent
 */
public record PlannedStop(RouteStop stop, LocalDateTime time, double battery) {
}