package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the {@link OrderLoad} summary of an order (USEI04).
 */
class OrderLoadTest {

    private static Order order(OrderItem... items) {
        Order order = new Order("O00001", "C0001", LocalDateTime.of(2026, 10, 6, 18, 30));
        for (OrderItem item : items) {
            order.addItem(item);
        }
        return order;
    }

    private static OrderItem item(double weight, double volume, boolean needsCooling) {
        return new OrderItem("Item", "Shop", weight, volume, needsCooling);
    }

    /**
     * Tests that the weight and volume of all items are added up.
     */
    @Test
    void sumsWeightAndVolumeOfAllItems() {
        OrderLoad load = OrderLoad.of(order(item(2.0, 5.0, false), item(3.5, 10.0, false), item(0.5, 1.0, false)));

        assertEquals(6.0, load.getTotalWeight(), 1e-9);
        assertEquals(16.0, load.getTotalVolume(), 1e-9);
        assertEquals(3, load.getItemCount());
        assertEquals(0, load.getCoolingItemCount());
    }

    /**
     * Tests an order where every item needs cooling.
     */
    @Test
    void allItemsNeedCooling() {
        OrderLoad load = OrderLoad.of(order(item(1.0, 1.0, true), item(1.0, 1.0, true)));

        assertTrue(load.isAllCooling());
        assertFalse(load.isMixedCooling());
        assertEquals("ALL", load.getCoolingDescription());
    }

    /**
     * Tests an order where no item needs cooling.
     */
    @Test
    void noItemNeedsCooling() {
        OrderLoad load = OrderLoad.of(order(item(1.0, 1.0, false), item(1.0, 1.0, false)));

        assertFalse(load.isAllCooling());
        assertFalse(load.isMixedCooling());
        assertEquals("NONE", load.getCoolingDescription());
    }

    /**
     * Tests an order that mixes items with and without cooling.
     */
    @Test
    void mixedCoolingItems() {
        OrderLoad load = OrderLoad.of(order(item(1.0, 1.0, true), item(1.0, 1.0, false)));

        assertFalse(load.isAllCooling());
        assertTrue(load.isMixedCooling());
        assertEquals(1, load.getCoolingItemCount());
        assertEquals("MIXED", load.getCoolingDescription());
    }

    /**
     * Tests that a null order or an order without items is rejected.
     */
    @Test
    void nullOrEmptyOrderIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> OrderLoad.of(null));
        assertThrows(IllegalArgumentException.class, () -> OrderLoad.of(order()));
    }
}
