package com.sgi.inventory.exception;

/**
 * Raised when a foreign key rule is broken, either because the referenced row
 * does not exist or because other rows still depend on the row being deleted.
 */
public class ReferenceViolationException extends DataAccessException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the broken reference
     * @param cause   the original error
     */
    public ReferenceViolationException(String message, Throwable cause) {
        super(message, cause);
    }
}
