package com.example.delivery;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * The plan of one robot: its stops with time and battery (USLP17 AC4, AC5, AC6, AC9).
 * The first stop is the start at the station and the last one the return to it.
 *
 * @param stops the planned stops, in order
 */
public record TripPlan(List<PlannedStop> stops) {

    /**
     * Keeps an unchangeable copy of the stops.
     */
    public TripPlan {
        stops = List.copyOf(stops);
    }

    /** @return the time the robot leaves its station (AC5) */
    public LocalDateTime start() {
        return stops.getFirst().time();
    }

    /** @return the time the robot is back at its station */
    public LocalDateTime returnTime() {
        return stops.getLast().time();
    }

    /** @return the battery when the robot leaves */
    public double batteryAtDeparture() {
        return stops.getFirst().battery();
    }

    /** @return the battery when the robot is back */
    public double batteryAtReturn() {
        return stops.getLast().battery();
    }

    /** @return the arrival time at the first shop */
    public LocalDateTime firstShopTime() {
        // TODO 5: go through the stops; return the time of the first one whose stop().type() is SHOP
        for(PlannedStop s : stops) {
            if(s.stop().type() == RouteStop.Type.SHOP) {
                return s.time();
            }
        }
        return null;
    }

    /**
     * AC6: at least 20% at departure and enough battery for the whole trip.
     *
     * @return true if the robot can do the trip
     */
    public boolean enoughBattery() {
        return batteryAtDeparture() >= TripRules.MIN_BATTERY && batteryAtReturn() >= 0;
    }

    /**
     * A1: the shops have 60 minutes to prepare the order, and the trip does not start before the processing.
     *
     * @param processedAt time the order is processed
     * @return true if the first shop is reached at least 60 minutes after the processing
     */
    public boolean preparedInTime(LocalDateTime processedAt) {
        // TODO 7: !firstShopTime().isBefore(processedAt.plusMinutes(TripRules.PREPARATION_MIN))
        //         && !start().isBefore(processedAt)
        return !Objects.requireNonNull(firstShopTime()).isBefore(processedAt.plusMinutes(TripRules.PREPARATION_MIN)) && !start().isBefore(processedAt);
    }
}