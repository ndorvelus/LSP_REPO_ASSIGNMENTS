package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when an operation refers to a registration identifier that does not exist.
 */
public class RegistrationNotFoundException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given registration identifier.
     *
     * @param registrationId the registration identifier involved in the failed operation
     */
    public RegistrationNotFoundException(String registrationId) {
        super("No registration with ID '" + registrationId + "' exists");
    }
}
