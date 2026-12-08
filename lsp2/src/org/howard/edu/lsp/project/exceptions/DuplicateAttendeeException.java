package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an attendee is created with an identifier that is already in use.
 */
public class DuplicateAttendeeException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given attendee identifier.
     *
     * @param attendeeId the attendee identifier involved in the failed operation
     */
    public DuplicateAttendeeException(String attendeeId) {
        super("An attendee with ID '" + attendeeId + "' already exists");
    }
}
