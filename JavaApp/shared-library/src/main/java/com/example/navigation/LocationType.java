package com.example.navigation;

import java.util.Optional;

/**
 * Type of a row of {@code locations.csv}.
 */
public enum LocationType {
    ENTRANCE("entrance"),
    MAIN_ENTRANCE("main_entrance"),
    ROBOT_STATION("robot_station"),
    DELIVERY_SPOT("delivery_spot");

    private final String fileName;

    LocationType(String fileName) {
        this.fileName = fileName;
    }

    /** The text used in the file. */
    public String fileName() {
        return fileName;
    }

    /** The type written in the file, or empty if the text is not a known type. */
    public static Optional<LocationType> fromFile(String text) {
        for (LocationType type : values()) {
            if (type.fileName.equals(text)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
