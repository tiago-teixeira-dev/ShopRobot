package com.example.navigation.cleaning;

/**
 * No cleaning route exists for the chosen space and station (USEI16, AC4); the message says why (D7).
 */
public class NoCleaningRouteException extends RuntimeException {

    public NoCleaningRouteException(String message) {
        super(message);
    }
}
