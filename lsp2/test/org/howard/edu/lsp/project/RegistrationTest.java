package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exceptions.RegistrationAlreadyCanceledException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Registration}: construction, validation, and
 * cancellation.
 */
public class RegistrationTest {

    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 12, 1, 12, 0);

    private Attendee attendee;
    private Event event;

    /**
     * Creates the attendee and event every registration test needs.
     */
    @BeforeEach
    public void setUp() {
        attendee = new Attendee("A1", "Jane", "Doe", "jane@howard.edu");
        event = new Event("E1", "Career Fair", "Spring fair", "Blackburn Center",
                LocalDateTime.of(2026, 12, 15, 10, 0), 50);
    }

    /**
     * A new registration keeps every value it was given and starts ACTIVE.
     */
    @Test
    @DisplayName("constructor stores every field and starts ACTIVE")
    public void testConstructorStoresFieldsAndStartsActive() {
        Registration registration = new Registration("REG-1", attendee, event, TIMESTAMP);

        assertEquals("REG-1", registration.getRegistrationId());
        assertSame(attendee, registration.getAttendee());
        assertSame(event, registration.getEvent());
        assertEquals(TIMESTAMP, registration.getTimestamp());
        assertEquals(RegistrationStatus.ACTIVE, registration.getStatus());
        assertTrue(registration.isActive());
    }

    /**
     * Every argument is required.
     */
    @Test
    @DisplayName("null or blank arguments are rejected")
    public void testBadArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Registration(null, attendee, event, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration(" ", attendee, event, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration("R", null, event, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration("R", attendee, null, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration("R", attendee, event, null));
    }

    /**
     * Canceling an ACTIVE registration makes it CANCELED.
     */
    @Test
    @DisplayName("cancel moves ACTIVE to CANCELED")
    public void testCancelActiveRegistration() {
        Registration registration = new Registration("REG-1", attendee, event, TIMESTAMP);
        registration.cancel();

        assertEquals(RegistrationStatus.CANCELED, registration.getStatus());
        assertFalse(registration.isActive());
    }

    /**
     * A CANCELED registration cannot be canceled again.
     */
    @Test
    @DisplayName("canceling twice throws")
    public void testCancelTwiceThrows() {
        Registration registration = new Registration("REG-1", attendee, event, TIMESTAMP);
        registration.cancel();

        RegistrationAlreadyCanceledException thrown =
                assertThrows(RegistrationAlreadyCanceledException.class, registration::cancel);
        assertTrue(thrown.getMessage().contains("REG-1"));
        assertEquals(RegistrationStatus.CANCELED, registration.getStatus());
    }
}
