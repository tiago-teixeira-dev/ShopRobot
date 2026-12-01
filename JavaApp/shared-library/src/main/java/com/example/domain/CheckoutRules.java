package com.example.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Rules of the checkout (USLP16) that are not in {@link DeliveryTimeRules} (D6, D7, A1 of the readme).
 */
public final class CheckoutRules {

    /** Minutes before the chosen time in which the delivery can happen (AC8). */
    public static final int TOLERANCE_BEFORE_MIN = 5;

    /** Minutes after the chosen time in which the delivery can happen (AC8). */
    public static final int TOLERANCE_AFTER_MIN = 10;

    /** Minutes the robot stays at the delivery spot (A1). */
    public static final int MINUTES_AT_SPOT = 10;

    /** Format of the dates shown to the customer, for example "2026-12-05 15:30". */
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    static final String INVALID_TIME = "Invalid time. Use HH:mm or yyyy-MM-dd HH:mm.";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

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

    /**
     * Reads the delivery time typed by the customer: "HH:mm" is a time of today, "yyyy-MM-dd HH:mm" a full date (D6).
     *
     * @param text  what the customer typed
     * @param today the date used when only the time is typed
     * @return the delivery time
     * @throws IllegalArgumentException if the text is not in one of the two formats
     */
    public static LocalDateTime parseDeliveryTime(String text, LocalDate today) {
        String value = text == null ? "" : text.trim();
        try {
            if (value.length() == 5) {
                return LocalDateTime.of(today, LocalTime.parse(value, TIME));
            }
            return LocalDateTime.parse(value, DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(INVALID_TIME, e);
        }
    }

    /**
     * Window in which the robots must be free: from the delivery time minus the estimated minutes
     * to the delivery time plus the minutes at the spot (A1).
     *
     * @param deliveryTime time chosen by the customer
     * @param minutes      estimated delivery time in minutes
     * @return the window
     */
    public static TimeWindow robotWindow(LocalDateTime deliveryTime, int minutes) {
        return new TimeWindow(deliveryTime.minusMinutes(minutes), deliveryTime.plusMinutes(MINUTES_AT_SPOT));
    }
}
