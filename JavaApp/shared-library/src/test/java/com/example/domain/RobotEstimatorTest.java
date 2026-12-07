package com.example.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests {@link RobotEstimator} without a database (USLP12, AC4).
 */
class RobotEstimatorTest {

    /** The fleet of the large robots.csv that USLP08 imports: 5 regular and 2 refrigerated robots of 25 kg and 80 l. */
    private static final List<FleetRobot> FLEET = fleet(5, 2);

    private static List<FleetRobot> fleet(int regular, int refrigerated) {
        List<FleetRobot> robots = new ArrayList<>();
        for (int i = 0; i < regular; i++) {
            robots.add(new FleetRobot("R1" + i, "ShopRobot 1" + i, 25.0, 80.0, false, 80, "READY"));
        }
        for (int i = 0; i < refrigerated; i++) {
            robots.add(new FleetRobot("R2" + i, "ShopRobot 2" + i, 25.0, 80.0, true, 80, "READY"));
        }
        return robots;
    }

    private static CartLine line(long productId, int quantity, String weight, String volume, boolean refrigerated) {
        return new CartLine(productId, "Product " + productId, 1L, "Shop A", quantity,
                new BigDecimal("10.00"), new BigDecimal(weight), new BigDecimal(volume), refrigerated);
    }

    /** Adds the lines the way the database does: unit value times quantity, by kind of product. */
    private static CartTotals totalsOf(List<CartLine> lines) {
        BigDecimal price = BigDecimal.ZERO;
        BigDecimal regularWeight = BigDecimal.ZERO;
        BigDecimal regularVolume = BigDecimal.ZERO;
        BigDecimal refrigeratedWeight = BigDecimal.ZERO;
        BigDecimal refrigeratedVolume = BigDecimal.ZERO;
        for (CartLine line : lines) {
            BigDecimal quantity = BigDecimal.valueOf(line.quantity());
            price = price.add(line.lineTotal());
            if (line.refrigerated()) {
                refrigeratedWeight = refrigeratedWeight.add(line.weight().multiply(quantity));
                refrigeratedVolume = refrigeratedVolume.add(line.volume().multiply(quantity));
            } else {
                regularWeight = regularWeight.add(line.weight().multiply(quantity));
                regularVolume = regularVolume.add(line.volume().multiply(quantity));
            }
        }
        return new CartTotals(price, regularWeight, regularVolume, refrigeratedWeight, refrigeratedVolume);
    }

    private static RobotEstimate estimate(List<FleetRobot> fleet, CartLine... lines) {
        List<CartLine> cart = List.of(lines);
        return RobotEstimator.estimate(cart, totalsOf(cart), fleet);
    }

    @Test
    @DisplayName("AC4 - a light regular cart needs one regular robot")
    void givenALightRegularCart_whenEstimating_thenOneRegularRobot() {
        RobotEstimate estimate = estimate(FLEET,
                line(101, 2, "3.2", "5", false),
                line(102, 1, "1.0", "8", false),
                line(201, 1, "1.5", "12", false));

        assertEquals(1, estimate.regularRobots());
        assertEquals(0, estimate.refrigeratedRobots());
        assertEquals(1, estimate.totalRobots());
    }

    @Test
    @DisplayName("AC4 - regular and refrigerated products are counted apart")
    void givenRegularAndRefrigeratedProducts_whenEstimating_thenTheyAreCountedApart() {
        RobotEstimate estimate = estimate(FLEET,
                line(101, 2, "3.2", "5", false),
                line(301, 4, "0.5", "2", true));

        assertEquals(1, estimate.regularRobots());
        assertEquals(1, estimate.refrigeratedRobots());
        assertEquals(2, estimate.totalRobots());
    }

    @Test
    @DisplayName("AC4 - the weight decides when it needs more robots than the volume")
    void givenHeavyProducts_whenEstimating_thenTheWeightDecidesTheRobots() {
        RobotEstimate estimate = estimate(FLEET, line(101, 3, "20", "1", false));

        assertEquals(3, estimate.regularRobots());
    }

    @Test
    @DisplayName("AC4 - the volume decides when it needs more robots than the weight")
    void givenBulkyProducts_whenEstimating_thenTheVolumeDecidesTheRobots() {
        RobotEstimate estimate = estimate(FLEET, line(101, 2, "1", "70", false));

        assertEquals(2, estimate.regularRobots());
    }

    @Test
    @DisplayName("D4, review of the client - 3 bags of 15 kg do not fit two in a robot of 25 kg: 3 robots, not 45 / 25 = 2")
    void givenThreeUnitsOfFifteenKg_whenEstimating_thenThreeRobots() {
        RobotEstimate estimate = estimate(FLEET, line(101, 3, "15", "10", false));

        assertEquals(3, estimate.regularRobots());
        assertTrue(estimate.accepted());
    }

    @Test
    @DisplayName("D4 - small units fill the space left in a robot: 20 + 5 + 5 + 15 kg need 2 robots")
    void givenSmallUnits_whenEstimating_thenTheyFillTheRobotsAlreadyUsed() {
        RobotEstimate estimate = estimate(FLEET,
                line(101, 1, "20", "10", false),
                line(102, 2, "5", "10", false),
                line(103, 1, "15", "10", false));

        assertEquals(2, estimate.regularRobots());
    }

    @Test
    @DisplayName("AC4 - exactly 25 kg and 80 l is one robot (the limits are inclusive)")
    void givenExactlyTheCapacityOfARobot_whenEstimating_thenOneRobot() {
        RobotEstimate estimate = estimate(FLEET, line(101, 1, "25", "80", false));

        assertEquals(1, estimate.regularRobots());
    }

    @Test
    @DisplayName("AC4 - 12.5 kg plus 12.5 kg is exactly 25 kg, so one robot")
    void givenTwoLinesOfTwelveAndAHalfKg_whenEstimating_thenOneRobot() {
        RobotEstimate estimate = estimate(FLEET,
                line(101, 1, "12.5", "10", false),
                line(102, 1, "12.5", "10", false));

        assertEquals(1, estimate.regularRobots());
    }

    @Test
    @DisplayName("AC4 - a robot over 30 kg or 80 l is not counted, so the capacity stays at 25 kg")
    void givenRobotsOverTheLimit_whenEstimating_thenTheyAreIgnored() {
        List<FleetRobot> fleet = new ArrayList<>(FLEET);
        fleet.add(new FleetRobot("R0003", "ShopRobot 3", 80.0, 320.0, false, 78, "READY"));
        fleet.add(new FleetRobot("R0001", "ShopRobot 1", 30.0, 100.0, false, 95, "READY"));

        RobotEstimate estimate = estimate(fleet, line(101, 1, "20", "40", false), line(102, 1, "20", "40", false));

        assertEquals(2, estimate.regularRobots());
    }

    @Test
    @DisplayName("AC4 - an empty cart needs no robots")
    void givenAnEmptyCart_whenEstimating_thenNoRobotsAreNeeded() {
        RobotEstimate estimate = estimate(FLEET);

        assertEquals(0, estimate.regularRobots());
        assertEquals(0, estimate.refrigeratedRobots());
        assertEquals(0, estimate.totalRobots());
        assertTrue(estimate.accepted());
    }

    @Test
    @DisplayName("AC5 - a cart that needs 4 robots is not accepted")
    void givenACartNeedingFourRobots_whenEstimating_thenTheOrderIsRefused() {
        // 88 kg of regular products: ceil(88 / 25) = 4 regular robots
        RobotEstimate estimate = estimate(FLEET, line(101, 4, "22", "10", false));

        assertEquals(4, estimate.totalRobots());
        assertFalse(estimate.accepted());
        assertEquals("it needs 4 robots (the maximum is 3)", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - a cart that needs exactly 3 robots is accepted")
    void givenACartNeedingExactlyThreeRobots_whenEstimating_thenTheOrderIsAccepted() {
        // 75 kg of regular products: 3 regular robots
        RobotEstimate estimate = estimate(FLEET, line(101, 3, "25", "10", false));

        assertEquals(3, estimate.totalRobots());
        assertTrue(estimate.accepted());
        assertNull(estimate.reason());
    }

    @Test
    @DisplayName("AC5 - a cart that needs 2 refrigerated robots is not accepted")
    void givenACartNeedingTwoRefrigeratedRobots_whenEstimating_thenTheOrderIsRefused() {
        // 30 kg of refrigerated products: 2 refrigerated robots, still only 2 robots in total
        RobotEstimate estimate = estimate(FLEET, line(301, 3, "10", "5", true));

        assertEquals(2, estimate.refrigeratedRobots());
        assertFalse(estimate.accepted());
        assertEquals("it needs 2 refrigerated robots (the maximum is 1)", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - 60 kg of refrigerated products need 3 refrigerated robots and are not accepted")
    void givenSixtyKgOfRefrigeratedProducts_whenEstimating_thenTheOrderIsRefused() {
        RobotEstimate estimate = estimate(FLEET, line(301, 3, "20", "5", true));

        assertEquals(3, estimate.refrigeratedRobots());
        assertFalse(estimate.accepted());
        assertEquals("it needs 3 refrigerated robots (the maximum is 1)", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - exactly 1 refrigerated robot and 2 regular robots in total is accepted")
    void givenExactlyOneRefrigeratedRobot_whenEstimating_thenTheOrderIsAccepted() {
        RobotEstimate estimate = estimate(FLEET,
                line(101, 2, "20", "10", false),
                line(301, 1, "25", "80", true));

        assertEquals(2, estimate.regularRobots());
        assertEquals(1, estimate.refrigeratedRobots());
        assertTrue(estimate.accepted());
    }

    @Test
    @DisplayName("AC5 - a unit heavier than the robots (26 kg) cannot be delivered")
    void givenAUnitHeavierThanAnyRobot_whenEstimating_thenTheOrderIsRefused() {
        RobotEstimate estimate = estimate(FLEET, line(101, 1, "26", "10", false));

        assertFalse(estimate.accepted());
        assertEquals("the product Product 101 does not fit in any robot", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - a unit larger than the robots (81 l) cannot be delivered")
    void givenAUnitLargerThanAnyRobot_whenEstimating_thenTheOrderIsRefused() {
        RobotEstimate estimate = estimate(FLEET, line(301, 1, "2", "81", true));

        assertFalse(estimate.accepted());
        assertEquals("the product Product 301 does not fit in any robot", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - refrigerated products and no refrigerated robot in the fleet")
    void givenNoRefrigeratedRobotInTheFleet_whenEstimating_thenTheOrderIsRefused() {
        RobotEstimate estimate = estimate(fleet(5, 0), line(301, 1, "2", "5", true));

        assertFalse(estimate.accepted());
        assertEquals("there is no refrigerated robot in the fleet", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - regular products and no regular robot in the fleet")
    void givenNoRegularRobotInTheFleet_whenEstimating_thenTheOrderIsRefused() {
        RobotEstimate estimate = estimate(fleet(0, 2), line(101, 1, "2", "5", false));

        assertFalse(estimate.accepted());
        assertEquals("there is no regular robot in the fleet", estimate.reason());
    }

    @Test
    @DisplayName("AC5 - an empty fleet refuses any cart")
    void givenAnEmptyFleet_whenEstimating_thenTheOrderIsRefused() {
        RobotEstimate estimate = estimate(List.of(), line(101, 1, "2", "5", false));

        assertFalse(estimate.accepted());
    }
}
