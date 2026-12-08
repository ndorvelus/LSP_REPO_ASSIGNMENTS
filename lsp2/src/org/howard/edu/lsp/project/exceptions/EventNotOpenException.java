package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when someone tries to register for an event that is CLOSED or
 * CANCELED.
 */
public class EventNotOpenException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given event and its current status.
     *
     * @param eventId the event that is not accepting registrations
     * @param status  the event's current status, for example "CLOSED"
     */
    public EventNotOpenException(String eventId, String status) {
        super("Event '" + eventId + "' is " + status + " and is not accepting registrations");
    }
}
