package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an event is created with an identifier that is already in use.
 */
public class DuplicateEventException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given event identifier.
     *
     * @param eventId the event identifier involved in the failed operation
     */
    public DuplicateEventException(String eventId) {
        super("An event with ID '" + eventId + "' already exists");
    }
}
