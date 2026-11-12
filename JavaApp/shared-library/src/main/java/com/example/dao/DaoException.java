package com.example.dao;

/**
 * Error of the data access layer.
 *
 * <p>Wraps the {@link java.sql.SQLException} of a failed database call, so the callers
 * do not depend on JDBC. The message says what failed and can be shown to the user;
 * the original error is kept as the cause.</p>
 */
public class DaoException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message what failed, for example "Error calling fn_get_levels"
     * @param cause   the original database error
     */
    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}