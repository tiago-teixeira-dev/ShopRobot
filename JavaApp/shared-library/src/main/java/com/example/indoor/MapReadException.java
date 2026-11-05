package com.example.indoor;

/**
 * The GeoJSON map file is missing, cannot be read or is not valid JSON (USEI06).
 */
public class MapReadException extends Exception {

    /**
     * @param message what went wrong
     */
    public MapReadException(String message) {
        super(message);
    }

    /**
     * @param message what went wrong
     * @param cause   the original error
     */
    public MapReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
