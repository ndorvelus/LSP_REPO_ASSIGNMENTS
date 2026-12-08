package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when a registration would exceed an event's maximum capacity.
 */
public class EventFullException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given event identifier.
     *
     * @param eventId the event identifier involved in the failed operation
     */
    public EventFullException(String eventId) {
        super("Event '" + eventId + "' has reached its maximum capacity");
    }
}
