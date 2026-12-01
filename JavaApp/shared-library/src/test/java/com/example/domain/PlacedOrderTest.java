package com.example.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the message of {@link PlacedOrder} (USLP16 AC8).
 */
class PlacedOrderTest {

    private static final DeliverySpot FNAC = new DeliverySpot(12, "FNAC", 0, -8.65484336, 41.18130500);

    @Test
    @DisplayName("The message has the number, the verification, the spot and the time with its tolerance")
    void messageHasNumberSpotTimeAndTolerance() {
        String nl = System.lineSeparator();
        PlacedOrder order = new PlacedOrder("O00123", LocalDateTime.of(2026, 12, 5, 15, 30), FNAC);

        assertEquals("Order O00123 created." + nl
                + "Your order now moves to verification and processing." + nl
                + "It should be delivered at level 0, near FNAC (-8.65484336, 41.18130500)"
                + " on 2026-12-05 at 15:30 (between 15:25 and 15:40)." + nl
                + "This estimate will be confirmed when the order is processed.", order.message());
    }

    @Test
    @DisplayName("The tolerance can cross midnight")
    void toleranceCrossesMidnight() {
        PlacedOrder order = new PlacedOrder("O00124", LocalDateTime.of(2026, 12, 5, 23, 55), FNAC);

        assertTrue(order.message().contains("on 2026-12-05 at 23:55 (between 23:50 and 00:05)"));
    }
}
