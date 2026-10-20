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
     * Tests that a new sub-order keeps its id, order id and cooling flag, and starts empty.
     */
    @Test
    @DisplayName("AC1 - a new sub-order has its id, order id and cooling flag, and no items")
    void ac1NewSubOrderIsEmpty() {
        SubOrder subOrder = new SubOrder("O1-1", "O1", true);

        assertEquals("O1-1", subOrder.getId());
        assertEquals("O1", subOrder.getOrderId());
        assertTrue(subOrder.isRefrigerated());
        assertEquals(0, subOrder.getItemCount());
        assertEquals(0.0, subOrder.getTotalWeight(), 1e-9);
        assertEquals(0.0, subOrder.getTotalVolume(), 1e-9);
    }

    /**
     * Tests that adding items updates the totals.
     */
    @Test
    @DisplayName("AC1 - adding items updates the total weight and volume")
    void ac1AddItemUpdatesTotals() {
        SubOrder subOrder = new SubOrder("O1-1", "O1", false);

        subOrder.addItem(item(2.0, 5.0, false));
        subOrder.addItem(item(3.5, 10.0, false));

        assertEquals(2, subOrder.getItemCount());
        assertEquals(5.5, subOrder.getTotalWeight(), 1e-9);
        assertEquals(15.0, subOrder.getTotalVolume(), 1e-9);
    }

    /**
     * Tests that a sub-order never mixes refrigerated and non-refrigerated items.
     */
    @Test
    @DisplayName("AC1 - a sub-order never mixes refrigerated and non-refrigerated items")
    void ac1SubOrderNeverMixesCooling() {
        SubOrder refrigerated = new SubOrder("O1-1", "O1", true);
        SubOrder nonRefrigerated = new SubOrder("O1-2", "O1", false);

        assertThrows(IllegalArgumentException.class, () -> refrigerated.addItem(item(1.0, 1.0, false)));
        assertThrows(IllegalArgumentException.class, () -> nonRefrigerated.addItem(item(1.0, 1.0, true)));
        assertEquals(0, refrigerated.getItemCount());
        assertEquals(0, nonRefrigerated.getItemCount());
    }

    /**
     * Tests that fits checks the limits and that the limits are inclusive.
     */
    @Test
    @DisplayName("AC1 - fits respects the weight and volume limits, which are inclusive")
    void ac1FitsRespectsInclusiveLimits() {
        SubOrder subOrder = new SubOrder("O1-1", "O1", false);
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
        SubOrder subOrder = new SubOrder("O1-1", "O1", false);
        subOrder.addItem(item(1.0, 1.0, false));

        assertThrows(UnsupportedOperationException.class, () -> subOrder.getItems().add(item(1.0, 1.0, false)));
    }

    /**
     * Tests that invalid arguments are rejected.
     */
    @Test
    @DisplayName("AC1 - invalid ids and a null item are rejected")
    void ac1InvalidArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SubOrder(null, "O1", false));
        assertThrows(IllegalArgumentException.class, () -> new SubOrder(" ", "O1", false));
        assertThrows(IllegalArgumentException.class, () -> new SubOrder("O1-1", null, false));
        assertThrows(IllegalArgumentException.class, () -> new SubOrder("O1-1", "O1", false).addItem(null));
    }
}
