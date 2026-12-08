package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exceptions.InvalidEventStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Event}: construction, argument validation, the
 * "has started" time check, detail updates, and status changes.
 *
 * <p>These tests sit in the same package as {@link Event}, so they can call
 * its package-private methods directly.</p>
 */
public class EventTest {

    private static final LocalDateTime EVENT_TIME = LocalDateTime.of(2026, 12, 15, 18, 0);

    private Event event;

    /**
     * Creates a fresh OPEN event before each test so tests stay independent.
     */
    @BeforeEach
    public void setUp() {
        event = new Event("E1", "Homecoming Concert", "Annual concert", "Burr Gymnasium", EVENT_TIME, 100);
    }

    // ===== Construction =====

    /**
     * A new event keeps every value it was given and starts OPEN.
     */
    @Test
    @DisplayName("constructor stores every field and starts OPEN")
    public void testConstructorStoresFieldsAndStartsOpen() {
        assertEquals("E1", event.getEventId());
        assertEquals("Homecoming Concert", event.getName());
        assertEquals("Annual concert", event.getDescription());
        assertEquals("Burr Gymnasium", event.getLocation());
        assertEquals(EVENT_TIME, event.getDateTime());
        assertEquals(100, event.getCapacity());
        assertEquals(EventStatus.OPEN, event.getStatus());
        assertTrue(event.isOpen());
    }

    /**
     * Boundary: the smallest legal capacity is 1.
     */
    @Test
    @DisplayName("capacity of 1 is accepted")
    public void testCapacityOfOneIsAccepted() {
        Event small = new Event("E2", "Office Hours", "One-on-one", "Douglass Hall", EVENT_TIME, 1);
        assertEquals(1, small.getCapacity());
    }

    /**
     * Boundary: a capacity of zero is rejected.
     */
    @Test
    @DisplayName("capacity of 0 is rejected")
    public void testZeroCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event("E2", "Name", "Desc", "Loc", EVENT_TIME, 0));
    }

    /**
     * A negative capacity is rejected.
     */
    @Test
    @DisplayName("negative capacity is rejected")
    public void testNegativeCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event("E2", "Name", "Desc", "Loc", EVENT_TIME, -5));
    }

    /**
     * Null and blank text values are rejected, one field at a time.
     */
    @Test
    @DisplayName("null or blank text fields are rejected")
    public void testNullOrBlankTextFieldsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Event(null, "N", "D", "L", EVENT_TIME, 10));
        assertThrows(IllegalArgumentException.class, () -> new Event("  ", "N", "D", "L", EVENT_TIME, 10));
        assertThrows(IllegalArgumentException.class, () -> new Event("E", null, "D", "L", EVENT_TIME, 10));
        assertThrows(IllegalArgumentException.class, () -> new Event("E", "", "D", "L", EVENT_TIME, 10));
        assertThrows(IllegalArgumentException.class, () -> new Event("E", "N", null, "L", EVENT_TIME, 10));
        assertThrows(IllegalArgumentException.class, () -> new Event("E", "N", "D", " ", EVENT_TIME, 10));
    }

    /**
     * A null date and time is rejected.
     */
    @Test
    @DisplayName("null date and time is rejected")
    public void testNullDateTimeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Event("E", "N", "D", "L", null, 10));
    }

    // ===== hasStarted =====

    /**
     * One minute before the event, it has not started.
     */
    @Test
    @DisplayName("hasStarted is false before the event time")
    public void testHasStartedFalseBeforeEventTime() {
        assertFalse(event.hasStarted(EVENT_TIME.minusMinutes(1)));
    }

    /**
     * Boundary: at exactly the event time, it counts as started.
     */
    @Test
    @DisplayName("hasStarted is true at exactly the event time")
    public void testHasStartedTrueAtExactEventTime() {
        assertTrue(event.hasStarted(EVENT_TIME));
    }

    /**
     * After the event time, it has started.
     */
    @Test
    @DisplayName("hasStarted is true after the event time")
    public void testHasStartedTrueAfterEventTime() {
        assertTrue(event.hasStarted(EVENT_TIME.plusDays(1)));
    }

    /**
     * hasStarted rejects a null time.
     */
    @Test
    @DisplayName("hasStarted rejects null")
    public void testHasStartedRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> event.hasStarted(null));
    }

    // ===== updateDetails =====

    /**
     * Updating replaces every detail but keeps the ID and status.
     */
    @Test
    @DisplayName("updateDetails replaces details and keeps ID and status")
    public void testUpdateDetailsReplacesDetails() {
        LocalDateTime newTime = EVENT_TIME.plusDays(2);
        event.updateDetails("New Name", "New Desc", "Cramton Auditorium", newTime, 250);

        assertEquals("E1", event.getEventId());
        assertEquals("New Name", event.getName());
        assertEquals("New Desc", event.getDescription());
        assertEquals("Cramton Auditorium", event.getLocation());
        assertEquals(newTime, event.getDateTime());
        assertEquals(250, event.getCapacity());
        assertEquals(EventStatus.OPEN, event.getStatus());
    }

    /**
     * An invalid update is rejected and leaves every field unchanged; it is
     * never applied halfway.
     */
    @Test
    @DisplayName("invalid update changes nothing")
    public void testInvalidUpdateChangesNothing() {
        assertThrows(IllegalArgumentException.class,
                () -> event.updateDetails("New Name", "New Desc", "New Loc", EVENT_TIME, 0));

        assertEquals("Homecoming Concert", event.getName());
        assertEquals("Annual concert", event.getDescription());
        assertEquals("Burr Gymnasium", event.getLocation());
        assertEquals(100, event.getCapacity());
    }

    // ===== Status changes =====

    /**
     * Closing an OPEN event makes it CLOSED.
     */
    @Test
    @DisplayName("close moves OPEN to CLOSED")
    public void testCloseOpenEvent() {
        event.close();
        assertEquals(EventStatus.CLOSED, event.getStatus());
        assertFalse(event.isOpen());
    }

    /**
     * A CLOSED event cannot be closed again.
     */
    @Test
    @DisplayName("closing a CLOSED event throws")
    public void testCloseClosedEventThrows() {
        event.close();
        assertThrows(InvalidEventStateException.class, () -> event.close());
        assertEquals(EventStatus.CLOSED, event.getStatus());
    }

    /**
     * A CANCELED event cannot be closed.
     */
    @Test
    @DisplayName("closing a CANCELED event throws")
    public void testCloseCanceledEventThrows() {
        event.cancel();
        assertThrows(InvalidEventStateException.class, () -> event.close());
        assertEquals(EventStatus.CANCELED, event.getStatus());
    }

    /**
     * Canceling an OPEN event makes it CANCELED.
     */
    @Test
    @DisplayName("cancel moves OPEN to CANCELED")
    public void testCancelOpenEvent() {
        event.cancel();
        assertEquals(EventStatus.CANCELED, event.getStatus());
        assertFalse(event.isOpen());
    }

    /**
     * A CLOSED event can still be canceled.
     */
    @Test
    @DisplayName("cancel moves CLOSED to CANCELED")
    public void testCancelClosedEvent() {
        event.close();
        event.cancel();
        assertEquals(EventStatus.CANCELED, event.getStatus());
    }

    /**
     * A CANCELED event cannot be canceled again.
     */
    @Test
    @DisplayName("canceling a CANCELED event throws")
    public void testCancelCanceledEventThrows() {
        event.cancel();
        assertThrows(InvalidEventStateException.class, () -> event.cancel());
    }
}
