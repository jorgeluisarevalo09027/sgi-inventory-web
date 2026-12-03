package com.sgi.inventory.exception;

/**
 * Generic error raised when the database cannot complete an operation.
 * It wraps the original {@link java.sql.SQLException} as its cause.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a user-facing message.
     *
     * @param message description of the problem
     */
    public DataAccessException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a user-facing message and the original cause.
     *
     * @param message description of the problem
     * @param cause   the original error
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
