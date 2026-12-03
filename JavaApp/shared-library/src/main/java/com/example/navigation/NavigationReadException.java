package com.example.navigation;

/**
 * The navigation files cannot be read at all: a file is missing, empty, or without a column that is needed.
 * Wrong rows inside a readable file are not an exception: they are reported as {@link DataIssue}s.
 */
public class NavigationReadException extends Exception {

    public NavigationReadException(String message) {
        super(message);
    }

    public NavigationReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
