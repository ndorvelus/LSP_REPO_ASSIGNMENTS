package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an attendee tries to register for an event they already hold
 * an ACTIVE registration for.
 */
public class DuplicateRegistrationException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given attendee and event.
     *
     * @param attendeeId the attendee who is already registered
     * @param eventId    the event they are already registered for
     */
    public DuplicateRegistrationException(String attendeeId, String eventId) {
        super("Attendee '" + attendeeId + "' is already registered for event '" + eventId + "'");
    }
}
