package com.example.delivery;

/**
 * A stop of the route of one robot (USLP17 AC4): where it is, what it does there and how far it moved
 * from the previous stop.
 *
 * @param type   what the robot does at the stop
 * @param name   name of the station, shop, elevator or delivery place
 * @param point  level and location of the stop
 * @param metres straight-line metres moved from the previous stop (0 for the first one)
 */
public record RouteStop(Type type, String name, MallPoint point, double metres) {

    /** What the robot does at a stop. */
    public enum Type {
        /** Leaves its station. */
        START,
        /** Picks up products at a shop (10 min). */
        SHOP,
        /** Enters an elevator on the current level. */
        ELEVATOR_IN,
        /** Leaves the elevator on the new level (5 min for the level change). */
        ELEVATOR_OUT,
        /** Delivers at the spot of the customer (waits 10 min). */
        DELIVERY,
        /** Is back at its station. */
        END
    }
}