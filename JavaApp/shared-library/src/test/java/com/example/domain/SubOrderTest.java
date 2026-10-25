package com.example.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the {@link SubOrder} class (USEI05).
 */
class SubOrderTest {

    private static OrderItem item(double weight, double volume, boolean needsCooling) {
        return new OrderItem("Item", "Shop", weight, volume, needsCooling);
    }

    /**
     * Tests that a new sub-order keeps its id and order id, starts empty and is not refrigerated.
     */
    @Test
    @DisplayName("AC1 - a new sub-order has its id and order id, no items and is not refrigerated")
    void ac1NewSubOrderIsEmpty() {
        SubOrder subOrder = new SubOrder("O1-1", "O1");

        assertEquals("O1-1", subOrder.getId());
        assertEquals("O1", subOrder.getOrderId());
        assertFalse(subOrder.isRefrigerated());
        assertEquals(0, subOrder.getItemCount());
        assertEquals(0, subOrder.getCoolingItemCount());
        assertEquals(0.0, subOrder.getTotalWeight(), 1e-9);
        assertEquals(0.0, subOrder.getTotalVolume(), 1e-9);
    }

    /**
     * Tests that adding items updates the totals.
     */
    @Test
    @DisplayName("AC1 - adding items updates the total weight and volume")
    void ac1AddItemUpdatesTotals() {
        SubOrder subOrder = new SubOrder("O1-1", "O1");

        subOrder.addItem(item(2.0, 5.0, false));
        subOrder.addItem(item(3.5, 10.0, false));

        assertEquals(2, subOrder.getItemCount());
        assertEquals(5.5, subOrder.getTotalWeight(), 1e-9);
        assertEquals(15.0, subOrder.getTotalVolume(), 1e-9);
    }

    /**
     * Tests that a sub-order may mix items with and without cooling (forum rule R4) and is refrigerated,
     * so it needs a robot with cooling, as soon as one of its items needs cooling (R1).
     */
    @Test
    @DisplayName("AC1 - a sub-order may mix cooling and dry items and is refrigerated as soon as one item needs cooling (R1, R4)")
    void ac1SubOrderMayMixCoolingAndIsRefrigeratedWithOneCoolingItem() {
        SubOrder subOrder = new SubOrder("O1-1", "O1");

        subOrder.addItem(item(2.0, 2.0, false));
        assertFalse(subOrder.isRefrigerated());

        subOrder.addItem(item(1.0, 1.0, true));
        subOrder.addItem(item(3.0, 3.0, false));

        assertTrue(subOrder.isRefrigerated());
        assertEquals(3, subOrder.getItemCount());
        assertEquals(1, subOrder.getCoolingItemCount());
        assertEquals(6.0, subOrder.getTotalWeight(), 1e-9);
    }

    /**
     * Tests that fits checks the limits and that the limits are inclusive.
     */
    @Test
    @DisplayName("AC1 - fits respects the weight and volume limits, which are inclusive")
    void ac1FitsRespectsInclusiveLimits() {
        SubOrder subOrder = new SubOrder("O1-1", "O1");
        subOrder.addItem(item(6.0, 6.0, false));

        assertTrue(subOrder.fits(item(4.0, 4.0, false), 10.0, 10.0));
        assertFalse(subOrder.fits(item(4.5, 1.0, false), 10.0, 10.0));
        assertFalse(subOrder.fits(item(1.0, 4.5, false), 10.0, 10.0));
    }

    /**
     * Tests that the item list cannot be changed from outside.
     */
    @Test
    @DisplayName("AC1 - the item list cannot be changed from outside")
    void ac1ItemsAreReadOnly() {
        SubOrder subOrder = new SubOrder("O1-1", "O1");
        subOrder.addItem(item(1.0, 1.0, false));

        assertThrows(UnsupportedOperationException.class, () -> subOrder.getItems().add(item(1.0, 1.0, false)));
    }

    /**
     * Tests that invalid arguments are rejected.
     */
    @Test
    @DisplayName("AC1 - invalid ids and a null item are rejected")
    void ac1InvalidArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SubOrder(null, "O1"));
        assertThrows(IllegalArgumentException.class, () -> new SubOrder(" ", "O1"));
        assertThrows(IllegalArgumentException.class, () -> new SubOrder("O1-1", null));
        assertThrows(IllegalArgumentException.class, () -> new SubOrder("O1-1", "O1").addItem(null));
    }
}
