package com.example.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the station occupancy derived by {@link SystemData} (USEI04).
 */
class SystemDataTest {

    private SystemData data;

    @BeforeEach
    void setUp() {
        data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 3, 0.0, 0.0));
        data.getStations().put("S002", new Station("S002", "South", 2, 0.0, 0.0));
        data.getRobots().put("R0001", new Robot("R0001", 50.0, 100.0, false, 90, Robot.READY, "S001"));
        data.getRobots().put("R0002", new Robot("R0002", 50.0, 100.0, false, 30, Robot.CHARGING, "S001"));
        data.getRobots().put("R0003", new Robot("R0003", 50.0, 100.0, false, 70, Robot.BUSY, "S001"));
        data.getRobots().put("R0004", new Robot("R0004", 50.0, 100.0, false, 60, Robot.READY, "S002"));
    }

    /**
     * Tests that BUSY robots and robots of other stations are not counted as parked.
     */
    @Test
    void countParkedRobotsIgnoresBusyRobotsAndOtherStations() {
        assertEquals(2, data.countParkedRobots("S001"));
        assertEquals(1, data.countParkedRobots("S002"));
    }

    /**
     * Tests that free spots are the capacity minus the parked robots.
     */
    @Test
    void freeSpotsIsCapacityMinusParkedRobots() {
        assertEquals(1, data.freeSpots("S001"));
        assertEquals(1, data.freeSpots("S002"));
    }

    /**
     * Tests that a robot that becomes BUSY frees its spot in the station.
     */
    @Test
    void robotThatBecomesBusyFreesItsSpot() {
        data.getRobots().get("R0001").setStatus(Robot.BUSY);

        assertEquals(1, data.countParkedRobots("S001"));
        assertEquals(2, data.freeSpots("S001"));
    }

    /**
     * Tests that an unknown station is rejected.
     */
    @Test
    void unknownStationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> data.countParkedRobots("S999"));
        assertThrows(IllegalArgumentException.class, () -> data.freeSpots("S999"));
    }
}
