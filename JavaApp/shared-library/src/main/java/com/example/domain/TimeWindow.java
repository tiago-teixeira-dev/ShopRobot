package com.example.domain;

import java.time.LocalDateTime;

/**
 * A period of time, for example the window in which the robots of an order must be free (USLP16 A1).
 *
 * @param start start of the window
 * @param end   end of the window, not before the start
 */
public record TimeWindow(LocalDateTime start, LocalDateTime end) {

    /**
     * Validates the window.
     *
     * @throws IllegalArgumentException if a time is missing or the end is before the start
     */
    public TimeWindow {
        if (start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException("The window needs a start and an end that is not before it.");
        }
    }
}
