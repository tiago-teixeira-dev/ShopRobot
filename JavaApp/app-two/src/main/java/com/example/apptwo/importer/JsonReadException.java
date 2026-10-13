package com.example.apptwo.importer;

/**
 * Thrown when a JSON file cannot be read: it does not exist,
 * cannot be opened, or is not valid JSON.
 *
 * <p>The message is meant to be shown to the user as it is.</p>
 */
public class JsonReadException extends Exception {

    /**
     * Creates the exception.
     *
     * @param message clear description of the problem, for the user
     * @param cause   original error
     */
    public JsonReadException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates the exception without an original error.
     *
     * @param message clear description of the problem, for the user
     */
    public JsonReadException(String message) {
        super(message);
    }
}