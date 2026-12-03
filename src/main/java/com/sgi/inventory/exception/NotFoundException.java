package com.sgi.inventory.exception;

/**
 * Raised when an entity with the requested identifier does not exist.
 */
public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of what was not found
     */
    public NotFoundException(String message) {
        super(message);
    }
}
