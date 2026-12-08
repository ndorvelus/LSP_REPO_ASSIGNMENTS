package org.howard.edu.lsp.project.exceptions;

/**
 * Base class for every invalid operation in the event registration system.
 *
 * <p>It is unchecked, so callers are not forced to wrap every call in
 * try/catch, but each public method documents the subclasses it can throw.
 * Catching this one type handles every rule violation in the system.</p>
 */
public class EventRegistrationException extends RuntimeException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message describing what went wrong.
     *
     * @param message description of the invalid operation
     */
    public EventRegistrationException(String message) {
        super(message);
    }
}
