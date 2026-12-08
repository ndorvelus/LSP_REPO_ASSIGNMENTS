package org.howard.edu.lsp.project;

/**
 * The lifecycle states of an {@link Event}.
 */
public enum EventStatus {
    /** The event accepts new registrations. */
    OPEN,
    /** The event no longer accepts new registrations. */
    CLOSED,
    /** The event has been canceled and accepts no registrations. */
    CANCELED
}
