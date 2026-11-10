package com.example.apptwo.importer;

import com.example.domain.FleetRobot;

import java.util.List;

/**
 * Result of reading robots.csv: the robots to save, how many were over the limits and the errors (USLP08).
 */
public record RobotImportResult(List<FleetRobot> robots, int ignored, List<String> errors) {
}
