package com.sgi.inventory.exception;

/**
 * Raised when the data supplied by the user does not satisfy a business rule.
 */
public class ValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the invalid data
     */
    public ValidationException(String message) {
        super(message);
    }
}
