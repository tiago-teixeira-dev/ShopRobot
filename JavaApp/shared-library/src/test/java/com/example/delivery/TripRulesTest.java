package com.example.delivery;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link TripRules} (USLP17 AC4, AC6): the numbers of the statement and the two calculations.
 */
class TripRulesTest {

    /**
     * Tests that the numbers of the statement are kept in one place (AC4, AC6).
     */
    @Test
    void AC4_rulesOfTheStatement() {
        assertEquals(50.0, TripRules.SPEED_M_PER_MIN, 1e-9);   // 3 km/h
        assertEquals(60, TripRules.PREPARATION_MIN);
        assertEquals(10, TripRules.SHOP_VISIT_MIN);
        assertEquals(5, TripRules.LEVEL_CHANGE_MIN);
        assertEquals(10, TripRules.WAIT_AT_SPOT_MIN);
        assertEquals(30_000.0, TripRules.RANGE_M, 1e-9);        // 30 km
        assertEquals(480.0, TripRules.USE_OUTSIDE_MIN, 1e-9);   // 8 h
        assertEquals(20.0, TripRules.MIN_BATTERY, 1e-9);
        assertEquals(10.0, TripRules.MIN_RETURN_BATTERY, 1e-9);
    }

    /**
     * Tests the time to move: at 3 km/h, 500 m take 10 minutes (AC4).
     */
    @Test
    void AC4_movingMinutesAt3KmPerHour() {
        assertEquals(10.0, TripRules.movingMinutes(500), 1e-9);
        assertEquals(60.0, TripRules.movingMinutes(3000), 1e-9);
        assertEquals(0.0, TripRules.movingMinutes(0), 1e-9);
    }

    /**
     * Tests the battery used by moving: 30 km use the whole battery (AC6, A3).
     */
    @Test
    void AC6_movingUsesBatteryByDistance() {
        assertEquals(100.0, TripRules.batteryUsed(30_000, 0), 1e-9);
        assertEquals(10.0, TripRules.batteryUsed(3_000, 0), 1e-9);
    }

    /**
     * Tests the battery used while stopped outside the station: 8 hours use the whole battery (AC6, A3).
     */
    @Test
    void AC6_stoppingUsesBatteryByTime() {
        assertEquals(100.0, TripRules.batteryUsed(0, 480), 1e-9);
        assertEquals(10.0, TripRules.batteryUsed(0, 48), 1e-9);
    }

    /**
     * Tests that moving and stopping are added (A3).
     */
    @Test
    void movingAndStoppingAreAdded() {
        assertEquals(20.0, TripRules.batteryUsed(3_000, 48), 1e-9);
    }

    /**
     * Tests that negative values are refused.
     */
    @Test
    void negativeValuesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> TripRules.movingMinutes(-1));
        assertThrows(IllegalArgumentException.class, () -> TripRules.batteryUsed(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> TripRules.batteryUsed(0, -1));
    }
}