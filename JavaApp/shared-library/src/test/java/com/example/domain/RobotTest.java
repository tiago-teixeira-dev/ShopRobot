package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the status change of the {@link Robot} class (USEI04).
 */
class RobotTest {

    private Robot readyRobot() {
        return new Robot("R0001", 50.0, 100.0, false, 80, Robot.READY, "S001");
    }

    /**
     * Tests that the four valid statuses are accepted.
     */
    @Test
    void setStatusAcceptsTheFourValidStatuses() {
        Robot robot = readyRobot();

        for (String status : new String[]{Robot.BUSY, Robot.CHARGING, Robot.MAINTENANCE, Robot.READY}) {
            robot.setStatus(status);
            assertEquals(status, robot.getStatus());
        }
    }

    /**
     * Tests that an unknown status is rejected and the old status is kept.
     */
    @Test
    void setStatusRejectsUnknownStatus() {
        Robot robot = readyRobot();

        assertThrows(IllegalArgumentException.class, () -> robot.setStatus("SLEEPING"));
        assertEquals(Robot.READY, robot.getStatus());
    }

    /**
     * Tests that a null status is rejected and the old status is kept.
     */
    @Test
    void setStatusRejectsNull() {
        Robot robot = readyRobot();

        assertThrows(IllegalArgumentException.class, () -> robot.setStatus(null));
        assertEquals(Robot.READY, robot.getStatus());
    }
}
