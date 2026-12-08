package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an event operation is not allowed in the event's current state,
 * for example closing an event that is not OPEN, canceling an event twice,
 * or modifying an event on or after its date.
 */
public class InvalidEventStateException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message describing why the operation is
     * not allowed.
     *
     * @param message description of the invalid operation
     */
    public InvalidEventStateException(String message) {
        super(message);
    }
}
