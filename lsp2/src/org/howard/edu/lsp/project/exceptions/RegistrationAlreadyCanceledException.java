package org.howard.edu.lsp.project.exceptions;

/**
 * Thrown when a registration that is already CANCELED is canceled again.
 */
public class RegistrationAlreadyCanceledException extends EventRegistrationException {

    /** Version identifier for serialization, required because exceptions are serializable. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception for the given registration identifier.
     *
     * @param registrationId the registration identifier involved in the failed operation
     */
    public RegistrationAlreadyCanceledException(String registrationId) {
        super("Registration '" + registrationId + "' is already canceled");
    }
}
