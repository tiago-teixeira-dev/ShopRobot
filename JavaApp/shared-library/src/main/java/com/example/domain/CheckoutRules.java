package com.example.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Rules of the checkout (USLP16) that are not in {@link DeliveryTimeRules}.
 */
public final class CheckoutRules {

    private CheckoutRules() {
    }

    /**
     * Earliest delivery time: now plus the estimated minutes, rounded up to the next minute (D6).
     *
     * @param now     current time
     * @param minutes estimated delivery time in minutes
     * @return the earliest time the customer can choose
     */
    public static LocalDateTime earliestDelivery(LocalDateTime now, int minutes) {
        if (now == null || minutes < 0) {
            throw new IllegalArgumentException("The time and a non-negative number of minutes are required.");
        }
        LocalDateTime earliest = now.plusMinutes(minutes);
        LocalDateTime wholeMinute = earliest.truncatedTo(ChronoUnit.MINUTES);
        return wholeMinute.equals(earliest) ? earliest : wholeMinute.plusMinutes(1);
    }
}
