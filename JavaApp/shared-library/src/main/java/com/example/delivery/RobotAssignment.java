package com.example.delivery;

/**
 * A sub-order with the robot chosen for it and its trip (USLP17 AC6, AC9).
 *
 * @param load  what the robot carries
 * @param robot the robot chosen
 * @param plan  its trip: stops, times and battery
 */
public record RobotAssignment(SubOrderLoad load, AvailableRobot robot, TripPlan plan) {
}