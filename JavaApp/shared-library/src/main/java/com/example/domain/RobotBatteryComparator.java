package com.example.domain;

import java.util.Comparator;

/**
 * Sorts robots by battery level, highest first (USEI02 - AC3).
 *
 * <p>When two robots have the same battery level, they are sorted by id,
 * so the result is always the same.</p>
 */
public class RobotBatteryComparator implements Comparator<Robot> {

    /**
     * Compares two robots by battery level (descending), then by id (ascending).
     *
     * @param a the first robot
     * @param b the second robot
     * @return a negative number if {@code a} comes first, a positive number
     *         if {@code b} comes first, or 0 if they are equal
     */
    @Override
    public int compare(Robot a, Robot b) {
        // USEI02 (10): b antes de a = ordem descendente
        int byBattery = Integer.compare(b.getBatteryPct(), a.getBatteryPct());
        if (byBattery != 0) {
            return byBattery;
        }
        return a.getId().compareTo(b.getId());
    }
}
