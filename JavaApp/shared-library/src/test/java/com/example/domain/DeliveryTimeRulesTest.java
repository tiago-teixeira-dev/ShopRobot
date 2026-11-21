package com.example.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link DeliveryTimeRules} without a database (USLP12, AC6).
 */
class DeliveryTimeRulesTest {

    private static List<BigDecimal> levels(String... values) {
        return Arrays.stream(values).map(value -> value == null ? null : new BigDecimal(value)).toList();
    }

    @Test
    @DisplayName("AC6 - one shop on one level: 60 + 10 + 0 + 10 = 80 minutes")
    void givenOneShopOnOneLevel_whenCalculatingTheTime_thenItIs80Minutes() {
        int changes = DeliveryTimeRules.levelChanges(levels("0"));

        assertEquals(80, DeliveryTimeRules.minutes(1, changes));
    }

    @Test
    @DisplayName("AC6 - three shops on levels -1, 0 and 1: 60 + 30 + 10 + 10 = 110 minutes")
    void givenThreeShopsOnThreeLevels_whenCalculatingTheTime_thenItIs110Minutes() {
        int changes = DeliveryTimeRules.levelChanges(levels("-1", "0", "1"));

        assertEquals(2, changes);
        assertEquals(110, DeliveryTimeRules.minutes(3, changes));
    }

    @Test
    @DisplayName("AC6 - two shops on the same level have no level change")
    void givenTwoShopsOnTheSameLevel_whenCountingLevelChanges_thenThereIsNone() {
        assertEquals(0, DeliveryTimeRules.levelChanges(levels("1", "1")));
    }

    @Test
    @DisplayName("AC6 - a shop without level is a visit but not a level change")
    void givenAShopWithoutLevel_whenCountingLevelChanges_thenItIsNotAChange() {
        assertEquals(0, DeliveryTimeRules.levelChanges(levels("0", null)));
        assertEquals(0, DeliveryTimeRules.levelChanges(levels((String) null)));
        assertEquals(1, DeliveryTimeRules.levelChanges(levels("0", null, "2")));
    }

    @Test
    @DisplayName("AC6 - negative and decimal levels count, and 2 and 2.00 are the same level")
    void givenNegativeAndDecimalLevels_whenCountingLevelChanges_thenEachDifferentLevelCounts() {
        assertEquals(2, DeliveryTimeRules.levelChanges(levels("-2", "0.5", "2", "2.00")));
    }

    @Test
    @DisplayName("AC6 - no shops, no level changes")
    void givenNoLevels_whenCountingLevelChanges_thenThereIsNone() {
        assertEquals(0, DeliveryTimeRules.levelChanges(List.of()));
    }

    @Test
    @DisplayName("AC6 - a negative number of shops or level changes is refused")
    void givenNegativeValues_whenCalculatingTheTime_thenItIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> DeliveryTimeRules.minutes(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> DeliveryTimeRules.minutes(1, -1));
    }
}
