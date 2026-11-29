package com.example.domain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link DeliverySpot} (USLP13): the text of AC5 and the validation of the spot.
 */
class DeliverySpotTest {

    private final Locale original = Locale.getDefault();

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(original);
    }

    @Test
    void AC5_confirmationText() {
        DeliverySpot spot = new DeliverySpot(12, "FNAC", 0, -8.65484336, 41.18130500);

        assertEquals("Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)",
                spot.confirmation());
    }

    @Test
    void AC2_descriptionWithoutPrefix() {
        DeliverySpot spot = new DeliverySpot(12, "FNAC", 0, -8.65484336, 41.18130500);

        assertEquals("level 0, near FNAC (-8.65484336, 41.18130500)", spot.description());
    }

    @Test
    void levelWithoutUselessZeros() {
        assertEquals("level 0.5, near Zara (-8.65000000, 41.18000000)",
                new DeliverySpot(1, "Zara", 0.5, -8.65, 41.18).description());
        assertEquals("level 1.25, near Zara (-8.65000000, 41.18000000)",
                new DeliverySpot(1, "Zara", 1.25, -8.65, 41.18).description());
    }

    @Test
    void negativeLevel() {
        assertEquals("level -1, near Continente (-8.65000000, 41.18000000)",
                new DeliverySpot(1, "Continente", -1, -8.65, 41.18).description());
    }

    @Test
    void eightDecimalsWithDotInAnyLocale() {
        Locale.setDefault(new Locale("pt", "PT"));

        assertEquals("level 0, near FNAC (-8.65484340, 41.18130500)",
                new DeliverySpot(12, "FNAC", 0, -8.6548434, 41.181305).description());
    }

    @Test
    void blankNameIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new DeliverySpot(12, " ", 0, -8.65, 41.18));
        assertThrows(IllegalArgumentException.class,
                () -> new DeliverySpot(12, null, 0, -8.65, 41.18));
    }

    @Test
    void pointOutOfRangeIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new DeliverySpot(12, "FNAC", 0, -181, 41.18));
        assertThrows(IllegalArgumentException.class,
                () -> new DeliverySpot(12, "FNAC", 0, -8.65, 91));
    }
}