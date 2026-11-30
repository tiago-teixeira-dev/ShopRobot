package com.example.export;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link ExportRange} (USLP18 AC1): the range of delivery dates.
 */
class ExportRangeTest {

    /**
     * Tests that two valid dates give the range, both days included (A1).
     */
    @Test
    void AC1_validRange() {
        ExportRange range = ExportRange.parse("2026-12-05", "2026-12-06");

        assertEquals(LocalDate.of(2026, 12, 5), range.from());
        assertEquals(LocalDate.of(2026, 12, 6), range.to());
    }

    /**
     * Tests that the same day is a valid range.
     */
    @Test
    void sameDayIsValid() {
        ExportRange range = ExportRange.parse("2026-12-05", "2026-12-05");

        assertEquals(range.from(), range.to());
    }

    /**
     * Tests that spaces around the dates are ignored.
     */
    @Test
    void spacesAreIgnored() {
        ExportRange range = ExportRange.parse(" 2026-12-05 ", "2026-12-06 ");

        assertEquals(LocalDate.of(2026, 12, 5), range.from());
    }

    /**
     * Tests that the start date after the end date is refused (D7).
     */
    @Test
    void fromAfterToIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> ExportRange.parse("2026-12-06", "2026-12-05"));

        assertEquals("The start date must not be after the end date.", e.getMessage());
    }

    /**
     * Tests that a date in another format, an impossible date or a missing date is refused (D7).
     */
    @Test
    void invalidDateIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> ExportRange.parse("05-12-2026", "2026-12-06"));
        assertThrows(IllegalArgumentException.class, () -> ExportRange.parse("2026-02-30", "2026-12-06"));
        assertThrows(IllegalArgumentException.class, () -> ExportRange.parse(null, "2026-12-06"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> ExportRange.parse("abc", "2026-12-06"));
        assertEquals("Invalid date: use YYYY-MM-DD.", e.getMessage());
    }
}