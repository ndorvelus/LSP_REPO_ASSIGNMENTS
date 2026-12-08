package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an operation refers to an event identifier that does not exist.
 */
public class EventNotFoundException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given event identifier.
     *
     * @param eventId the event identifier involved in the failed operation
     */
    public EventNotFoundException(String eventId) {
        super("No event with ID '" + eventId + "' exists");
    }
}
