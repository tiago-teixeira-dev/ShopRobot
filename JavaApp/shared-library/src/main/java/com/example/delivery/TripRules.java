package com.example.delivery;

/**
 * Numbers of the statement for the trips of the robots (USLP17 AC4, AC6, D11), kept in one place so that
 * a change from the forum is one line.
 */
public final class TripRules {

    /** Speed of a robot: 3 km/h = 50 metres per minute. */
    public static final double SPEED_M_PER_MIN = 3000.0 / 60;

    /** Minutes the shops need to prepare the order (A1). */
    public static final int PREPARATION_MIN = 60;

    /** Minutes of each shop visit. */
    public static final int SHOP_VISIT_MIN = 10;

    /** Minutes of each level change by elevator. */
    public static final int LEVEL_CHANGE_MIN = 5;

    /** Minutes the robot waits at the delivery spot after the delivery time. */
    public static final int WAIT_AT_SPOT_MIN = 10;

    /** Metres a robot moves with 100% of battery (30 km). */
    public static final double RANGE_M = 30_000;

    /** Minutes a robot can be stopped outside its station with 100% of battery (8 h). */
    public static final double USE_OUTSIDE_MIN = 8 * 60;

    /** Minimum battery at departure, in percent. */
    public static final double MIN_BATTERY = 20.0;

    /**
     * Minimum battery when the robot is back at its station, in percent. The client asked for "some minimum
     * battery for returning" (forum, 07/12 and 09/12); 10% is our assumption: a lithium-ion pack is not
     * used down to empty, so the robot keeps a reserve.
     */
    public static final double MIN_RETURN_BATTERY = 10.0;

    private TripRules() {
    }

    /**
     * Minutes to move the given distance at 3 km/h (AC4).
     *
     * @param metres distance in metres
     * @return the minutes
     * @throws IllegalArgumentException if the distance is negative
     */
    public static double movingMinutes(double metres) {
        if(metres < 0) {
            throw new IllegalArgumentException("The distance cannot be negative.");
        }

        return metres / SPEED_M_PER_MIN;
    }

    /**
     * Battery used, in percent, by moving and by being stopped outside the station (AC6, A3):
     * moving uses metres / 30 km, stopping uses minutes / 8 h, and both are added.
     *
     * @param movedMetres    metres moved
     * @param stoppedMinutes minutes stopped outside the station
     * @return the battery used, in percent
     * @throws IllegalArgumentException if a value is negative
     */
    public static double batteryUsed(double movedMetres, double stoppedMinutes) {
        if(movedMetres < 0 || stoppedMinutes < 0) {
            throw new IllegalArgumentException("The values cannot be negative.");
        }

        return 100 * movedMetres / RANGE_M + 100 * stoppedMinutes / USE_OUTSIDE_MIN;
    }
}