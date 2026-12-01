package com.example.delivery;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of {@link SubOrderSplitter} (USLP17 AC3, D5): refrigerated apart, First Fit Decreasing by weight,
 * at most 3 robots and 1 refrigerated.
 */
class SubOrderSplitterTest {

    private static final MallPoint P = new MallPoint(0, -8.655, 41.18);
    private static final AvailableRobot REGULAR = new AvailableRobot("R0002", 80, 25, 80, false, "S001", P);
    private static final AvailableRobot COLD = new AvailableRobot("R0005", 80, 25, 80, true, "S002", P);

    private final SubOrderSplitter splitter = new SubOrderSplitter();

    /** A line of the order with the given units, weight and volume per unit. */
    private static OrderLine line(int id, String name, int quantity, double weight, double volume, boolean cold) {
        return new OrderLine(id, "P" + id, name, quantity, weight, volume, cold, 100, "Shop", P);
    }

    /** Units of a product in a sub-order. */
    private static int units(SubOrderLoad load, String name) {
        return load.items().stream()
                .filter(i -> i.line().productName().equals(name))
                .mapToInt(SubOrderLoad.Item::quantity)
                .sum();
    }

    /**
     * Tests an order that fits in one robot (AC3).
     */
    @Test
    void AC3_fitsInOneRobot() {
        List<SubOrderLoad> loads = splitter.split(
                List.of(line(1, "Book", 2, 1, 2, false), line(2, "Lamp", 1, 3, 10, false)),
                List.of(REGULAR, COLD));

        assertEquals(1, loads.size());
        assertEquals(2, units(loads.get(0), "Book"));
        assertEquals(1, units(loads.get(0), "Lamp"));
    }

    /**
     * Tests a split by weight: 4 units of 10 kg in robots of 25 kg give two robots with 2 units each (AC3).
     */
    @Test
    void AC3_splitByWeight() {
        List<SubOrderLoad> loads = splitter.split(List.of(line(1, "Water", 4, 10, 10, false)), List.of(REGULAR));

        assertEquals(2, loads.size());
        assertEquals(2, units(loads.get(0), "Water"));
        assertEquals(2, units(loads.get(1), "Water"));
    }

    /**
     * Tests a split by volume: 3 units of 30 litres in robots of 80 litres (AC3).
     */
    @Test
    void AC3_splitByVolume() {
        List<SubOrderLoad> loads = splitter.split(List.of(line(1, "Pillow", 3, 1, 30, false)), List.of(REGULAR));

        assertEquals(2, loads.size());
        assertEquals(2, units(loads.get(0), "Pillow"));
        assertEquals(1, units(loads.get(1), "Pillow"));
    }

    /**
     * Tests that the heaviest units go first (D5): 15 + 10 fill the first robot, the other 10 goes to the second.
     */
    @Test
    void D5_heaviestFirst() {
        List<SubOrderLoad> loads = splitter.split(
                List.of(line(1, "Light", 2, 10, 1, false), line(2, "Heavy", 1, 15, 1, false)),
                List.of(REGULAR));

        assertEquals(2, loads.size());
        assertEquals(1, units(loads.get(0), "Heavy"));
        assertEquals(1, units(loads.get(0), "Light"));
        assertEquals(1, units(loads.get(1), "Light"));
    }

    /**
     * Tests that refrigerated products go apart, in a refrigerated sub-order (forum USLP12).
     */
    @Test
    void refrigeratedApart() {
        List<SubOrderLoad> loads = splitter.split(
                List.of(line(1, "Book", 1, 1, 1, false), line(2, "Milk", 2, 1, 1, true)),
                List.of(REGULAR, COLD));

        assertEquals(2, loads.size());
        assertFalse(loads.get(0).refrigerated());
        assertEquals(1, units(loads.get(0), "Book"));
        assertTrue(loads.get(1).refrigerated());
        assertEquals(2, units(loads.get(1), "Milk"));
    }

    /**
     * Tests that more than 3 robots cancel the order (D5).
     */
    @Test
    void moreThanThreeRobotsIsRejected() {
        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> splitter.split(List.of(line(1, "Water", 8, 10, 10, false)), List.of(REGULAR)));

        assertEquals("The order needs more than 3 robots.", e.getMessage());
    }

    /**
     * Tests that more than 1 refrigerated robot cancels the order (D5).
     */
    @Test
    void moreThanOneRefrigeratedRobotIsRejected() {
        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> splitter.split(List.of(line(1, "Ice", 3, 10, 10, true)), List.of(COLD)));

        assertEquals("The order needs more than 1 refrigerated robot.", e.getMessage());
    }

    /**
     * Tests that a unit no robot can carry cancels the order.
     */
    @Test
    void unitTooHeavyIsRejected() {
        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> splitter.split(List.of(line(1, "Sofa", 1, 40, 10, false)), List.of(REGULAR)));

        assertEquals("No robot can carry Sofa.", e.getMessage());
    }

    /**
     * Tests that refrigerated products without a refrigerated robot cancel the order.
     */
    @Test
    void noRefrigeratedRobotIsRejected() {
        OrderRejectedException e = assertThrows(OrderRejectedException.class,
                () -> splitter.split(List.of(line(1, "Milk", 1, 1, 1, true)), List.of(REGULAR)));

        assertEquals("No refrigerated robot is available.", e.getMessage());
    }
}