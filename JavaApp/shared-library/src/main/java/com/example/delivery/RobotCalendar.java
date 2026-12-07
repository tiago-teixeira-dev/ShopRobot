package com.example.delivery;

import java.time.LocalDateTime;

/**
 * Tells if a robot is free for a whole trip (USLP17 AC6, D3).
 *
 * <p>The robots are first read for the time every trip must cover (at the delivery spot); the exact window
 * of a trip is only known after it is planned, so it is checked here, robot by robot.</p>
 */
@FunctionalInterface
public interface RobotCalendar {

    /** A calendar where every robot is always free (tests without reservations). */
    RobotCalendar ALWAYS_FREE = (robotId, start, end) -> true;

    /**
     * Tells if the robot has no reserved trip that overlaps the window.
     *
     * @param robotId id of the robot
     * @param start   time the robot leaves its station
     * @param end     time the robot is back at its station
     * @return true if the robot is free in the whole window
     */
    boolean isFree(String robotId, LocalDateTime start, LocalDateTime end);
}
