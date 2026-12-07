package com.example.apptwo.importer;

import com.example.domain.FleetRobot;

import java.util.List;

/**
 * Result of reading robots.csv (USLP08, USLP15): the robots to save, how many were over the limits,
 * the robots that are not READY (id and status, not imported) and the errors.
 *
 * @param robots   the robots to save: within the limits and READY
 * @param ignored  number of robots over 30 kg or 80 l
 * @param notReady the robots within the limits that are not READY, as "R0007 (CHARGING)"
 * @param errors   the invalid lines
 */
public record RobotImportResult(List<FleetRobot> robots, int ignored, List<String> notReady, List<String> errors) {
}
