package com.example.domain;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Default delivery spot of a customer (USLP13): a place of the mall, with its level and location point.
 *
 * @param areaId    id of the place (AREA.area_id)
 * @param placeName name of the place
 * @param level     level number of the place (0, 0.5, -1...)
 * @param longitude longitude of the point of the place
 * @param latitude  latitude of the point of the place
 */
public record DeliverySpot(int areaId, String placeName, double level,
                           double longitude, double latitude) {

    /**
     * Validates the spot.
     *
     * @throws IllegalArgumentException if the name is missing or the point is out of range
     */
    public DeliverySpot {
        if(placeName == null || placeName.isBlank()) {
            throw new IllegalArgumentException("The place name is required.");
        }

        if(longitude <-180 || longitude > 180 || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("The point of the place is out of range.");
        }
    }

    /**
     * Text of the spot without a prefix (AC2, AC5), e.g. "level 0, near FNAC (-8.65484336, 41.18130500)".
     * The level has no useless zeros; longitude first, then latitude, each with 8 decimals and a dot.
     *
     * @return the text of the spot
     */
    public String description() {
        return "level " + levelText() + ", near " + placeName
                + " (" + String.format(Locale.ROOT, "%.8f", longitude)
                + ", " + String.format(Locale.ROOT, "%.8f", latitude) + ")";
    }

    /**
     * Message shown when the spot is saved (AC5).
     *
     * @return "Selected delivery spot in " followed by {@link #description()}
     */
    public String confirmation() {
        return "Selected delivery spot in " + description();
    }

    /**
     * Level without useless zeros: 0.0 -> "0", 0.5 -> "0.5", -1.0 -> "-1".
     *
     * @return the level as text
     */
    private String levelText() {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }
}