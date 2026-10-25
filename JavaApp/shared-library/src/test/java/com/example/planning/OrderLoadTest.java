package com.example.planning;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.SubOrder;
import org.junit.jupiter.api.DisplayName;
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
     * Tests that a load needs cooling as soon as one item needs cooling (USEI04, R1), also for a sub-order.
     */
    @Test
    @DisplayName("AC1 - the load needs cooling when at least one item needs cooling (USEI04, R1)")
    void ac1NeedsCoolingWhenAnyItemNeedsCooling() {
        SubOrder refrigerated = new SubOrder("O00001-1", "O00001");
        refrigerated.addItem(item(1.0, 1.0, true));

        assertTrue(OrderLoad.of(order(item(1.0, 1.0, true), item(1.0, 1.0, true))).needsCooling());
        assertTrue(OrderLoad.of(order(item(1.0, 1.0, true), item(1.0, 1.0, false))).needsCooling());
        assertFalse(OrderLoad.of(order(item(1.0, 1.0, false), item(1.0, 1.0, false))).needsCooling());
        assertTrue(OrderLoad.ofSubOrder(refrigerated).needsCooling());
    }

    /**
     * Tests that a null order or an order without items is rejected.
     */
    @Test
    void nullOrEmptyOrderIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> OrderLoad.of(null));
        assertThrows(IllegalArgumentException.class, () -> OrderLoad.of(order()));
    }

    /**
     * Tests that the load of a sub-order uses its totals and its items that need cooling (USEI05),
     * also for a sub-order that mixes items with and without cooling (forum rule R4).
     */
    @Test
    @DisplayName("AC2 - the load of a sub-order has its totals and its cooling items, also when mixed (R4)")
    void ac2LoadOfSubOrder() {
        SubOrder refrigerated = new SubOrder("O00001-1", "O00001");
        refrigerated.addItem(item(1.5, 2.0, true));
        refrigerated.addItem(item(0.5, 1.0, true));
        SubOrder nonRefrigerated = new SubOrder("O00001-2", "O00001");
        nonRefrigerated.addItem(item(4.0, 9.0, false));
        SubOrder mixed = new SubOrder("O00001-3", "O00001");
        mixed.addItem(item(1.0, 1.0, true));
        mixed.addItem(item(2.0, 2.0, false));

        OrderLoad coolingLoad = OrderLoad.ofSubOrder(refrigerated);
        OrderLoad otherLoad = OrderLoad.ofSubOrder(nonRefrigerated);
        OrderLoad mixedLoad = OrderLoad.ofSubOrder(mixed);

        assertEquals(2.0, coolingLoad.getTotalWeight(), 1e-9);
        assertEquals(3.0, coolingLoad.getTotalVolume(), 1e-9);
        assertEquals(2, coolingLoad.getItemCount());
        assertTrue(coolingLoad.isAllCooling());
        assertEquals("NONE", otherLoad.getCoolingDescription());
        assertEquals(1, mixedLoad.getCoolingItemCount());
        assertTrue(mixedLoad.needsCooling());
        assertEquals("MIXED", mixedLoad.getCoolingDescription());
    }

    /**
     * Tests that a null sub-order or a sub-order without items is rejected (USEI05).
     */
    @Test
    @DisplayName("AC2 - a null or empty sub-order is rejected")
    void ac2NullOrEmptySubOrderIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> OrderLoad.ofSubOrder(null));
        assertThrows(IllegalArgumentException.class,
                () -> OrderLoad.ofSubOrder(new SubOrder("O00001-1", "O00001")));
    }
}
