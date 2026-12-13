package com.example.apptwo.importer;

import com.example.domain.FleetRobot;

import java.util.List;

/**
 * Result of reading robots.csv (USLP08, USLP15): the robots to save, how many were over the limits and
 * the errors.
 *
 * @param robots  the robots to save: within the limits, in any state
 * @param ignored number of robots over 30 kg or 80 l
 * @param errors  the invalid lines
 */
public record RobotImportResult(List<FleetRobot> robots, int ignored, List<String> errors) {
}
