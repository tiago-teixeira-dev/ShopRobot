package com.example.dao;

import com.example.domain.FleetRobot;

import java.util.List;

/**
 * Database access to the robots of the fleet (USLP08).
 */
public interface RobotDao {

    /** Saves a robot; returns true if it was created, false if it was updated. */
    boolean save(FleetRobot robot);

    /** Returns the robots of the fleet, the regular ones first. */
    List<FleetRobot> findFleet();
}
