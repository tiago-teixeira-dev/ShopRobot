package com.example.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link CheckoutRules} (USLP16, D6).
 */
class CheckoutRulesTest {

    @Test
    @DisplayName("The earliest delivery is now plus the estimated minutes")
    void earliestDeliveryAddsTheMinutes() {
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 5),
                CheckoutRules.earliestDelivery(LocalDateTime.of(2026, 12, 5, 13, 30), 95));
    }

    @Test
    @DisplayName("Seconds are rounded up to the next minute")
    void earliestDeliveryRoundsUp() {
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 6),
                CheckoutRules.earliestDelivery(LocalDateTime.of(2026, 12, 5, 13, 30, 1), 95));
    }

    @Test
    @DisplayName("The estimate can cross midnight")
    void earliestDeliveryNextDay() {
        assertEquals(LocalDateTime.of(2026, 12, 6, 0, 35),
                CheckoutRules.earliestDelivery(LocalDateTime.of(2026, 12, 5, 23, 0), 95));
    }

    @Test
    @DisplayName("A missing time or negative minutes are refused")
    void invalidArgumentsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> CheckoutRules.earliestDelivery(null, 95));
        assertThrows(IllegalArgumentException.class,
                () -> CheckoutRules.earliestDelivery(LocalDateTime.of(2026, 12, 5, 13, 30), -1));
    }
}
