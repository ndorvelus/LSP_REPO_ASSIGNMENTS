package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an operation refers to an attendee identifier that does not exist.
 */
public class AttendeeNotFoundException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given attendee identifier.
     *
     * @param attendeeId the attendee identifier involved in the failed operation
     */
    public AttendeeNotFoundException(String attendeeId) {
        super("No attendee with ID '" + attendeeId + "' exists");
    }
}
