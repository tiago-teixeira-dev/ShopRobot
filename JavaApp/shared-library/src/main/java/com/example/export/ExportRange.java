package com.example.export;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Range of delivery dates of an export (USLP18 AC1), both days included (A1).
 *
 * @param from first delivery day
 * @param to   last delivery day
 */
public record ExportRange(LocalDate from, LocalDate to) {

    /** Message used when a date is missing or not in the format YYYY-MM-DD. */
    static final String INVALID_DATE = "Invalid date: use YYYY-MM-DD.";

    /** Message used when the start date is after the end date. */
    static final String FROM_AFTER_TO = "The start date must not be after the end date.";

    /**
     * Validates the range.
     *
     * @throws IllegalArgumentException if a date is missing or from is after to
     */
    public ExportRange {
        if(from == null || to == null) {
            throw new IllegalArgumentException(INVALID_DATE);
        }

        if(from.isAfter(to)) {
            throw new IllegalArgumentException(FROM_AFTER_TO);
        }
    }

    /**
     * Creates the range from the dates typed by the System Operator.
     *
     * @param from first day, as YYYY-MM-DD
     * @param to   last day, as YYYY-MM-DD
     * @return the range
     * @throws IllegalArgumentException with {@value #INVALID_DATE} or {@value #FROM_AFTER_TO}
     */
    public static ExportRange parse(String from, String to) {
        return new ExportRange(parseDate(from), parseDate(to));
    }

    /**
     * Reads one date.
     *
     * @param text date as YYYY-MM-DD (spaces around are ignored)
     * @return the date
     * @throws IllegalArgumentException with {@value #INVALID_DATE} if it is null or not a valid date
     */
    private static LocalDate parseDate(String text) {
        if(text == null) {
            throw new IllegalArgumentException(INVALID_DATE);
        }
        try {
          return LocalDate.parse(text.trim());
        }catch (DateTimeParseException e) {
            throw new IllegalArgumentException(INVALID_DATE);
        }
    }
}