package com.example.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Estimates how many robots a cart needs and whether the order can be accepted (USLP12, AC4 and AC5).
 *
 * <p>Pure business rules, with no access to the database. The estimate uses only the totals of
 * weight and volume (A1). Regular and refrigerated products are counted apart (A2, D4), and only
 * the robots of the fleet that carry at most {@link #MAX_ROBOT_WEIGHT} kg and
 * {@link #MAX_ROBOT_VOLUME} litres are used (D3).</p>
 */
public final class RobotEstimator {

    /** Heaviest load, in kg, that a robot can have to count for the estimate (statement and client, 2026-11-05). */
    public static final BigDecimal MAX_ROBOT_WEIGHT = new BigDecimal("30");

    /** Largest volume, in litres, that a robot can have to count for the estimate. */
    public static final BigDecimal MAX_ROBOT_VOLUME = new BigDecimal("80");

    /** Most robots an order can need in total (AC5): more than 3 is refused. */
    public static final int MAX_ROBOTS = 3;

    /** Most refrigerated robots an order can need (AC5): more than 1 is refused. */
    public static final int MAX_REFRIGERATED_ROBOTS = 1;

    private RobotEstimator() {
    }

    /**
     * Estimates the robots needed for the cart.
     *
     * @param lines  the lines of the cart
     * @param totals the totals of the cart
     * @param fleet  the robots of the fleet; robots over 30 kg or 80 l are ignored
     * @return the number of robots of each kind, and whether the order is accepted (D5) and why not
     */
    public static RobotEstimate estimate(List<CartLine> lines, CartTotals totals, List<FleetRobot> fleet) {
        boolean hasRegular = lines.stream().anyMatch(line -> !line.refrigerated());
        boolean hasRefrigerated = lines.stream().anyMatch(CartLine::refrigerated);
        Capacity regularCapacity = capacity(fleet, false);
        Capacity refrigeratedCapacity = capacity(fleet, true);
        int regular = hasRegular
                ? robotsFor(totals.regularWeight(), totals.regularVolume(), regularCapacity) : 0;
        int refrigerated = hasRefrigerated
                ? robotsFor(totals.refrigeratedWeight(), totals.refrigeratedVolume(), refrigeratedCapacity) : 0;

        String reason = refusalReason(lines, regular, refrigerated,
                hasRegular && regularCapacity == null, hasRefrigerated && refrigeratedCapacity == null,
                regularCapacity, refrigeratedCapacity);
        return new RobotEstimate(regular, refrigerated, reason == null, reason);
    }

    /**
     * Applies D5: the order is refused if the fleet has no robot of a kind the cart needs, if a single
     * unit does not fit in a robot, if it needs more than 3 robots or more than 1 refrigerated robot (AC5).
     *
     * @return why the order cannot be accepted, or null if it can
     */
    private static String refusalReason(List<CartLine> lines, int regular, int refrigerated,
                                        boolean noRegularRobot, boolean noRefrigeratedRobot,
                                        Capacity regularCapacity, Capacity refrigeratedCapacity) {
        if (noRegularRobot) {
            return "there is no regular robot in the fleet";
        }
        if (noRefrigeratedRobot) {
            return "there is no refrigerated robot in the fleet";
        }
        for (CartLine line : lines) {
            Capacity capacity = line.refrigerated() ? refrigeratedCapacity : regularCapacity;
            if (line.weight().compareTo(capacity.weight()) > 0 || line.volume().compareTo(capacity.volume()) > 0) {
                return "the product " + line.productName() + " does not fit in any robot";
            }
        }
        if (regular + refrigerated > MAX_ROBOTS) {
            return "it needs " + (regular + refrigerated) + " robots (the maximum is " + MAX_ROBOTS + ")";
        }
        if (refrigerated > MAX_REFRIGERATED_ROBOTS) {
            return "it needs " + refrigerated + " refrigerated robots (the maximum is "
                    + MAX_REFRIGERATED_ROBOTS + ")";
        }
        return null;
    }

    /**
     * Largest weight and volume carried by the robots of one kind that are within the limits (D3).
     *
     * @param weight largest weight, in kg
     * @param volume largest volume, in litres
     */
    private record Capacity(BigDecimal weight, BigDecimal volume) {
    }

    private static Capacity capacity(List<FleetRobot> fleet, boolean refrigerated) {
        BigDecimal weight = null;
        BigDecimal volume = null;
        for (FleetRobot robot : fleet) {
            BigDecimal robotWeight = BigDecimal.valueOf(robot.maxWeight());
            BigDecimal robotVolume = BigDecimal.valueOf(robot.maxVolume());
            if (robot.refrigerated() != refrigerated
                    || robotWeight.compareTo(MAX_ROBOT_WEIGHT) > 0
                    || robotVolume.compareTo(MAX_ROBOT_VOLUME) > 0) {
                continue;
            }
            if (weight == null || robotWeight.compareTo(weight) > 0) {
                weight = robotWeight;
            }
            if (volume == null || robotVolume.compareTo(volume) > 0) {
                volume = robotVolume;
            }
        }
        return weight == null ? null : new Capacity(weight, volume);
    }

    /** D4: the larger of the robots needed for the weight and for the volume, at least one. */
    private static int robotsFor(BigDecimal weight, BigDecimal volume, Capacity capacity) {
        if (capacity == null) {
            return 0;
        }
        int byWeight = weight.divide(capacity.weight(), 0, RoundingMode.CEILING).intValueExact();
        int byVolume = volume.divide(capacity.volume(), 0, RoundingMode.CEILING).intValueExact();
        return Math.max(1, Math.max(byWeight, byVolume));
    }
}
