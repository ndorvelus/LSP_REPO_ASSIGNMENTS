package org.howard.edu.lsp.project;

/**
 * The states of a {@link Registration}.
 */
public enum RegistrationStatus {
    /** The registration is in effect and holds a spot in the event. */
    ACTIVE,
    /** The registration was canceled and no longer holds a spot. */
    CANCELED
}
