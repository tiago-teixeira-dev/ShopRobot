package com.example.domain;

/**
 * Estimate of the robots needed to deliver a cart (USLP12, AC4 and AC5).
 *
 * @param regularRobots      robots without cooling needed for the regular products
 * @param refrigeratedRobots robots with cooling needed for the refrigerated products
 * @param accepted           true if the order can be accepted
 * @param reason             why the order cannot be accepted, or null if it can
 */
public record RobotEstimate(int regularRobots, int refrigeratedRobots, boolean accepted, String reason) {

    /**
     * Returns the estimate of a cart with no products.
     *
     * @return no robots, accepted
     */
    public static RobotEstimate none() {
        return new RobotEstimate(0, 0, true, null);
    }

    /**
     * Returns the number of robots of both kinds.
     *
     * @return regular plus refrigerated robots
     */
    public int totalRobots() {
        return regularRobots + refrigeratedRobots;
    }
}
