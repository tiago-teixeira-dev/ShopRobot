package com.example.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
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

    @Test
    @DisplayName("HH:mm is a time of today")
    void timeOnlyIsToday() {
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 30),
                CheckoutRules.parseDeliveryTime(" 15:30 ", LocalDate.of(2026, 12, 5)));
    }

    @Test
    @DisplayName("yyyy-MM-dd HH:mm is a full date")
    void fullDateIsAccepted() {
        assertEquals(LocalDateTime.of(2026, 12, 6, 10, 0),
                CheckoutRules.parseDeliveryTime("2026-12-06 10:00", LocalDate.of(2026, 12, 5)));
    }

    @Test
    @DisplayName("Any other text is an invalid time")
    void invalidTextIsRefused() {
        LocalDate today = LocalDate.of(2026, 12, 5);
        for (String text : new String[]{"abc", "", "25:00", "9:30", "2026-13-01 10:00", "05/12/2026 10:00"}) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> CheckoutRules.parseDeliveryTime(text, today));
            assertEquals("Invalid time. Use HH:mm or yyyy-MM-dd HH:mm.", e.getMessage());
        }
    }

    @Test
    @DisplayName("The robots must be free from the delivery minus the estimate to 10 minutes after it")
    void robotWindowCoversTheWholeDelivery() {
        TimeWindow window = CheckoutRules.robotWindow(LocalDateTime.of(2026, 12, 5, 15, 30), 95);

        assertEquals(LocalDateTime.of(2026, 12, 5, 13, 55), window.start());
        assertEquals(LocalDateTime.of(2026, 12, 5, 15, 40), window.end());
    }
}
