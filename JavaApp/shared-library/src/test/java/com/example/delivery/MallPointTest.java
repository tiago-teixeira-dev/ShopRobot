package com.example.delivery;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of {@link MallPoint} (USLP17 AC4): the straight-line distance between two points of the mall.
 */
class MallPointTest {

    /**
     * Tests that the same point is at 0 m.
     */
    @Test
    void samePointIsZero() {
        MallPoint p = new MallPoint(0, -8.655, 41.181);

        assertEquals(0.0, p.distanceTo(p), 1e-9);
    }

    /**
     * Tests a known distance going north: 0.001 degrees of latitude is about 111.19 m.
     */
    @Test
    void AC4_distanceNorth() {
        MallPoint a = new MallPoint(0, -8.655, 41.181);
        MallPoint b = new MallPoint(0, -8.655, 41.182);

        assertEquals(111.19, a.distanceTo(b), 0.1);
    }

    /**
     * Tests a known distance going east: at latitude 41.18, 0.001 degrees of longitude is about 83.7 m.
     */
    @Test
    void AC4_distanceEast() {
        MallPoint a = new MallPoint(0, -8.655, 41.18);
        MallPoint b = new MallPoint(0, -8.654, 41.18);

        assertEquals(83.7, a.distanceTo(b), 0.2);
    }

    /**
     * Tests that the distance is the same in both directions.
     */
    @Test
    void distanceIsSymmetric() {
        MallPoint a = new MallPoint(0, -8.655, 41.181);
        MallPoint b = new MallPoint(1, -8.653, 41.183);

        assertEquals(a.distanceTo(b), b.distanceTo(a), 1e-9);
    }

    /**
     * Tests that only the horizontal distance counts: the same point on another level is at 0 m
     * (the level change is counted in minutes, not in metres).
     */
    @Test
    void levelDoesNotChangeTheDistance() {
        MallPoint a = new MallPoint(0, -8.655, 41.181);
        MallPoint b = new MallPoint(1, -8.655, 41.181);

        assertEquals(0.0, a.distanceTo(b), 1e-9);
    }

    /**
     * Tests the check of the level.
     */
    @Test
    void sameLevel() {
        assertTrue(new MallPoint(0, -8.655, 41.181).sameLevel(new MallPoint(0, -8.6, 41.1)));
        assertFalse(new MallPoint(0, -8.655, 41.181).sameLevel(new MallPoint(0.5, -8.655, 41.181)));
    }

    /**
     * Tests that a point out of range is refused.
     */
    @Test
    void pointOutOfRangeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new MallPoint(0, -181, 41.18));
        assertThrows(IllegalArgumentException.class, () -> new MallPoint(0, -8.65, 91));
    }
}