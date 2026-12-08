package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.howard.edu.lsp.project.exceptions.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exceptions.DuplicateAttendeeException;
import org.howard.edu.lsp.project.exceptions.DuplicateEventException;
import org.howard.edu.lsp.project.exceptions.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exceptions.EventFullException;
import org.howard.edu.lsp.project.exceptions.EventNotFoundException;
import org.howard.edu.lsp.project.exceptions.EventNotOpenException;
import org.howard.edu.lsp.project.exceptions.EventRegistrationException;
import org.howard.edu.lsp.project.exceptions.InvalidEventStateException;
import org.howard.edu.lsp.project.exceptions.RegistrationAlreadyCanceledException;
import org.howard.edu.lsp.project.exceptions.RegistrationNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link EventRegistrationSystem}, covering every functional
 * requirement (spec section 4) and business rule (spec section 5).
 *
 * <p>The system reads time from a fixed clock set to {@link #NOW}, so tests
 * about "before the event date" always give the same result, no matter when
 * they run.</p>
 */
public class EventRegistrationSystemTest {

    /** The moment the fixed clock always reports. */
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 12, 0);

    /** A date safely after {@link #NOW}. */
    private static final LocalDateTime FUTURE = LocalDateTime.of(2026, 12, 15, 18, 0);

    private EventRegistrationSystem system;

    /**
     * Creates a fresh system with a fixed clock before each test, so no test
     * can see data left behind by another.
     */
    @BeforeEach
    public void setUp() {
        Clock fixedClock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        system = new EventRegistrationSystem(fixedClock);
    }

    // ===== Helpers =====

    /**
     * Creates an event in the future with the given ID and capacity.
     *
     * @param eventId  the event identifier
     * @param capacity the event capacity
     * @return the created event
     */
    private Event createEvent(String eventId, int capacity) {
        return system.createEvent(eventId, "Event " + eventId, "Description", "Blackburn Center", FUTURE, capacity);
    }

    /**
     * Creates an attendee with the given ID and a matching email address.
     *
     * @param attendeeId the attendee identifier
     * @return the created attendee
     */
    private Attendee createAttendee(String attendeeId) {
        return system.createAttendee(attendeeId, "First" + attendeeId, "Last" + attendeeId,
                attendeeId.toLowerCase() + "@howard.edu");
    }

    // ===== Constructors =====

    /**
     * The default constructor uses the real clock and works.
     */
    @Test
    @DisplayName("default constructor creates a working system")
    public void testDefaultConstructor() {
        EventRegistrationSystem realClockSystem = new EventRegistrationSystem();
        Event event = realClockSystem.createEvent("E1", "N", "D", "L", LocalDateTime.now().plusYears(1), 5);
        assertSame(event, realClockSystem.getEvent("E1"));
    }

    /**
     * A null clock is rejected.
     */
    @Test
    @DisplayName("null clock is rejected")
    public void testNullClockIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new EventRegistrationSystem(null));
    }

    // ===== Create and retrieve events =====

    /**
     * A created event can be retrieved by its ID and starts OPEN.
     */
    @Test
    @DisplayName("createEvent stores an OPEN event that getEvent returns")
    public void testCreateAndGetEvent() {
        Event created = system.createEvent("E1", "Homecoming", "Concert", "Yard", FUTURE, 100);

        Event found = system.getEvent("E1");
        assertSame(created, found);
        assertEquals("Homecoming", found.getName());
        assertEquals(EventStatus.OPEN, found.getStatus());
        assertEquals(100, system.getRemainingCapacity("E1"));
    }

    /**
     * Rule: no duplicate event IDs. The original event is left untouched.
     */
    @Test
    @DisplayName("duplicate event ID is rejected and original kept")
    public void testDuplicateEventIdIsRejected() {
        Event original = createEvent("E1", 10);

        assertThrows(DuplicateEventException.class,
                () -> system.createEvent("E1", "Other", "Other", "Other", FUTURE, 99));
        assertSame(original, system.getEvent("E1"));
        assertEquals(10, system.getEvent("E1").getCapacity());
        assertEquals(1, system.getAllEvents().size());
    }

    /**
     * Invalid event details are rejected and nothing is stored.
     */
    @Test
    @DisplayName("invalid event is rejected and not stored")
    public void testInvalidEventIsNotStored() {
        assertThrows(IllegalArgumentException.class,
                () -> system.createEvent("E1", "", "D", "L", FUTURE, 10));
        assertThrows(EventNotFoundException.class, () -> system.getEvent("E1"));
    }

    /**
     * Retrieving an unknown event throws.
     */
    @Test
    @DisplayName("getEvent with unknown ID throws")
    public void testGetUnknownEventThrows() {
        EventNotFoundException thrown = assertThrows(EventNotFoundException.class, () -> system.getEvent("NOPE"));
        assertTrue(thrown.getMessage().contains("NOPE"));
    }

    /**
     * getAllEvents returns events in creation order and cannot be modified.
     */
    @Test
    @DisplayName("getAllEvents lists events in creation order")
    public void testGetAllEvents() {
        Event first = createEvent("E1", 5);
        Event second = createEvent("E2", 5);

        List<Event> all = system.getAllEvents();
        assertEquals(List.of(first, second), all);
        assertThrows(UnsupportedOperationException.class, () -> all.add(first));
    }

    // ===== Update events =====

    /**
     * Before the event date, every detail can be changed.
     */
    @Test
    @DisplayName("updateEvent before the event date changes details")
    public void testUpdateEventBeforeDate() {
        createEvent("E1", 10);
        LocalDateTime newTime = FUTURE.plusDays(1);

        Event updated = system.updateEvent("E1", "New Name", "New Desc", "Cramton", newTime, 20);

        assertEquals("New Name", updated.getName());
        assertEquals("New Desc", updated.getDescription());
        assertEquals("Cramton", updated.getLocation());
        assertEquals(newTime, updated.getDateTime());
        assertEquals(20, updated.getCapacity());
    }

    /**
     * Boundary: an event that starts exactly now can no longer be modified.
     */
    @Test
    @DisplayName("updateEvent at exactly the event time throws")
    public void testUpdateEventAtExactEventTimeThrows() {
        system.createEvent("E1", "Name", "Desc", "Loc", NOW, 10);

        assertThrows(InvalidEventStateException.class,
                () -> system.updateEvent("E1", "New", "New", "New", FUTURE, 10));
        assertEquals("Name", system.getEvent("E1").getName());
    }

    /**
     * Boundary: one minute before the event, it can still be modified.
     */
    @Test
    @DisplayName("updateEvent one minute before the event time succeeds")
    public void testUpdateEventOneMinuteBeforeSucceeds() {
        system.createEvent("E1", "Name", "Desc", "Loc", NOW.plusMinutes(1), 10);

        system.updateEvent("E1", "New", "Desc", "Loc", NOW.plusMinutes(1), 10);
        assertEquals("New", system.getEvent("E1").getName());
    }

    /**
     * An event whose date has passed cannot be modified.
     */
    @Test
    @DisplayName("updateEvent after the event date throws")
    public void testUpdateEventAfterDateThrows() {
        system.createEvent("E1", "Name", "Desc", "Loc", NOW.minusDays(1), 10);

        assertThrows(InvalidEventStateException.class,
                () -> system.updateEvent("E1", "New", "New", "New", FUTURE, 10));
    }

    /**
     * Rule: capacity can never be exceeded, so it cannot be lowered below the
     * number of attendees already registered.
     */
    @Test
    @DisplayName("capacity cannot be lowered below registrations")
    public void testUpdateCapacityBelowRegistrationsThrows() {
        createEvent("E1", 5);
        for (String id : List.of("A1", "A2", "A3")) {
            createAttendee(id);
            system.register(id, "E1");
        }

        assertThrows(InvalidEventStateException.class,
                () -> system.updateEvent("E1", "N", "D", "L", FUTURE, 2));
        assertEquals(5, system.getEvent("E1").getCapacity());
    }

    /**
     * Boundary: capacity can be lowered to exactly the number registered.
     */
    @Test
    @DisplayName("capacity can be lowered to exactly the number registered")
    public void testUpdateCapacityToExactRegistrationCount() {
        createEvent("E1", 5);
        for (String id : List.of("A1", "A2", "A3")) {
            createAttendee(id);
            system.register(id, "E1");
        }

        system.updateEvent("E1", "N", "D", "L", FUTURE, 3);
        assertEquals(3, system.getEvent("E1").getCapacity());
        assertEquals(0, system.getRemainingCapacity("E1"));
    }

    /**
     * Invalid new values are rejected and nothing changes.
     */
    @Test
    @DisplayName("updateEvent with invalid values changes nothing")
    public void testUpdateEventWithInvalidValues() {
        createEvent("E1", 10);

        assertThrows(IllegalArgumentException.class, () -> system.updateEvent("E1", "N", "D", "L", FUTURE, 0));
        assertThrows(IllegalArgumentException.class, () -> system.updateEvent("E1", " ", "D", "L", FUTURE, 10));
        assertEquals("Event E1", system.getEvent("E1").getName());
        assertEquals(10, system.getEvent("E1").getCapacity());
    }

    /**
     * Updating an unknown event throws.
     */
    @Test
    @DisplayName("updateEvent with unknown ID throws")
    public void testUpdateUnknownEventThrows() {
        assertThrows(EventNotFoundException.class, () -> system.updateEvent("NOPE", "N", "D", "L", FUTURE, 10));
    }

    // ===== Close and cancel events =====

    /**
     * Rule: a CLOSED event accepts no new registrations, but keeps the ones
     * it already has.
     */
    @Test
    @DisplayName("closed event rejects registrations and keeps existing ones")
    public void testCloseEventBlocksRegistration() {
        createEvent("E1", 10);
        createAttendee("A1");
        createAttendee("A2");
        system.register("A1", "E1");

        Event closed = system.closeEvent("E1");

        assertEquals(EventStatus.CLOSED, closed.getStatus());
        assertThrows(EventNotOpenException.class, () -> system.register("A2", "E1"));
        assertEquals(1, system.getAttendeesForEvent("E1").size());
    }

    /**
     * An event can only be closed once.
     */
    @Test
    @DisplayName("closing an event twice throws")
    public void testCloseEventTwiceThrows() {
        createEvent("E1", 10);
        system.closeEvent("E1");
        assertThrows(InvalidEventStateException.class, () -> system.closeEvent("E1"));
    }

    /**
     * Rule: a CANCELED event accepts no new registrations.
     */
    @Test
    @DisplayName("canceled event rejects registrations")
    public void testCancelEventBlocksRegistration() {
        createEvent("E1", 10);
        createAttendee("A1");

        Event canceled = system.cancelEvent("E1");

        assertEquals(EventStatus.CANCELED, canceled.getStatus());
        EventNotOpenException thrown =
                assertThrows(EventNotOpenException.class, () -> system.register("A1", "E1"));
        assertTrue(thrown.getMessage().contains("CANCELED"));
    }

    /**
     * A CLOSED event can still be canceled.
     */
    @Test
    @DisplayName("closed event can be canceled")
    public void testCancelClosedEvent() {
        createEvent("E1", 10);
        system.closeEvent("E1");
        assertEquals(EventStatus.CANCELED, system.cancelEvent("E1").getStatus());
    }

    /**
     * An event can only be canceled once.
     */
    @Test
    @DisplayName("canceling an event twice throws")
    public void testCancelEventTwiceThrows() {
        createEvent("E1", 10);
        system.cancelEvent("E1");
        assertThrows(InvalidEventStateException.class, () -> system.cancelEvent("E1"));
    }

    /**
     * Closing or canceling an unknown event throws.
     */
    @Test
    @DisplayName("close or cancel with unknown ID throws")
    public void testCloseOrCancelUnknownEventThrows() {
        assertThrows(EventNotFoundException.class, () -> system.closeEvent("NOPE"));
        assertThrows(EventNotFoundException.class, () -> system.cancelEvent("NOPE"));
    }

    // ===== Attendees =====

    /**
     * A created attendee can be retrieved by its ID.
     */
    @Test
    @DisplayName("createAttendee stores an attendee that getAttendee returns")
    public void testCreateAndGetAttendee() {
        Attendee created = system.createAttendee("A1", "Jane", "Doe", "jane@howard.edu");

        Attendee found = system.getAttendee("A1");
        assertSame(created, found);
        assertEquals("Jane", found.getFirstName());
        assertEquals("Doe", found.getLastName());
        assertEquals("jane@howard.edu", found.getEmail());
    }

    /**
     * Rule: no duplicate attendee IDs. The original attendee is left untouched.
     */
    @Test
    @DisplayName("duplicate attendee ID is rejected and original kept")
    public void testDuplicateAttendeeIdIsRejected() {
        Attendee original = system.createAttendee("A1", "Jane", "Doe", "jane@howard.edu");

        assertThrows(DuplicateAttendeeException.class,
                () -> system.createAttendee("A1", "John", "Smith", "john@howard.edu"));
        assertSame(original, system.getAttendee("A1"));
        assertEquals("Jane", system.getAttendee("A1").getFirstName());
    }

    /**
     * Invalid attendee details are rejected and nothing is stored.
     */
    @Test
    @DisplayName("invalid attendee is rejected and not stored")
    public void testInvalidAttendeeIsNotStored() {
        assertThrows(IllegalArgumentException.class, () -> system.createAttendee("A1", "Jane", "Doe", "not-an-email"));
        assertThrows(AttendeeNotFoundException.class, () -> system.getAttendee("A1"));
    }

    /**
     * Retrieving an unknown attendee throws.
     */
    @Test
    @DisplayName("getAttendee with unknown ID throws")
    public void testGetUnknownAttendeeThrows() {
        assertThrows(AttendeeNotFoundException.class, () -> system.getAttendee("NOPE"));
    }

    // ===== Register =====

    /**
     * A successful registration links the right attendee and event, is
     * ACTIVE, is stamped with the current time, and uses one spot.
     */
    @Test
    @DisplayName("register creates an ACTIVE registration")
    public void testRegisterSuccess() {
        Event event = createEvent("E1", 10);
        Attendee attendee = createAttendee("A1");

        Registration registration = system.register("A1", "E1");

        assertEquals("REG-1", registration.getRegistrationId());
        assertSame(attendee, registration.getAttendee());
        assertSame(event, registration.getEvent());
        assertEquals(NOW, registration.getTimestamp());
        assertEquals(RegistrationStatus.ACTIVE, registration.getStatus());
        assertSame(registration, system.getRegistration("REG-1"));
        assertEquals(9, system.getRemainingCapacity("E1"));
    }

    /**
     * Registration requires the attendee to exist.
     */
    @Test
    @DisplayName("register with unknown attendee throws")
    public void testRegisterUnknownAttendeeThrows() {
        createEvent("E1", 10);
        assertThrows(AttendeeNotFoundException.class, () -> system.register("NOPE", "E1"));
        assertEquals(10, system.getRemainingCapacity("E1"));
    }

    /**
     * Registration requires the event to exist.
     */
    @Test
    @DisplayName("register with unknown event throws")
    public void testRegisterUnknownEventThrows() {
        createAttendee("A1");
        assertThrows(EventNotFoundException.class, () -> system.register("A1", "NOPE"));
        assertTrue(system.getEventsForAttendee("A1").isEmpty());
    }

    /**
     * Rule: an attendee cannot register twice for the same event.
     */
    @Test
    @DisplayName("registering twice for the same event throws")
    public void testDuplicateRegistrationThrows() {
        createEvent("E1", 10);
        createAttendee("A1");
        system.register("A1", "E1");

        assertThrows(DuplicateRegistrationException.class, () -> system.register("A1", "E1"));
        assertEquals(1, system.getAttendeesForEvent("E1").size());
        assertEquals(9, system.getRemainingCapacity("E1"));
    }

    /**
     * One attendee can register for several different events.
     */
    @Test
    @DisplayName("one attendee can register for different events")
    public void testRegisterForMultipleEvents() {
        createEvent("E1", 10);
        createEvent("E2", 10);
        createAttendee("A1");

        system.register("A1", "E1");
        system.register("A1", "E2");

        assertEquals(2, system.getEventsForAttendee("A1").size());
    }

    /**
     * Boundary and rule: filling an event to exactly its capacity works, and
     * the next registration is rejected, so capacity is never exceeded.
     */
    @Test
    @DisplayName("event fills to exactly capacity, then rejects")
    public void testCapacityIsNeverExceeded() {
        createEvent("E1", 2);
        createAttendee("A1");
        createAttendee("A2");
        createAttendee("A3");

        system.register("A1", "E1");
        system.register("A2", "E1");
        assertEquals(0, system.getRemainingCapacity("E1"));

        assertThrows(EventFullException.class, () -> system.register("A3", "E1"));
        assertEquals(2, system.getAttendeesForEvent("E1").size());
        assertTrue(system.getEventsForAttendee("A3").isEmpty());
    }

    /**
     * Boundary: an event with capacity 1 holds exactly one attendee.
     */
    @Test
    @DisplayName("capacity-1 event holds exactly one attendee")
    public void testCapacityOfOne() {
        createEvent("E1", 1);
        createAttendee("A1");
        createAttendee("A2");

        system.register("A1", "E1");
        assertThrows(EventFullException.class, () -> system.register("A2", "E1"));
    }

    /**
     * Registration IDs are unique and never reused, even after a cancellation.
     */
    @Test
    @DisplayName("registration IDs are unique and not reused")
    public void testRegistrationIdsAreUnique() {
        createEvent("E1", 10);
        createAttendee("A1");
        createAttendee("A2");

        Registration first = system.register("A1", "E1");
        system.cancelRegistration(first.getRegistrationId());
        Registration second = system.register("A2", "E1");
        Registration third = system.register("A1", "E1");

        assertEquals("REG-1", first.getRegistrationId());
        assertEquals("REG-2", second.getRegistrationId());
        assertEquals("REG-3", third.getRegistrationId());
    }

    // ===== Cancel registration =====

    /**
     * Rule: canceling a registration frees its spot, so a full event can
     * accept someone new.
     */
    @Test
    @DisplayName("canceling a registration frees capacity")
    public void testCancelRegistrationFreesCapacity() {
        createEvent("E1", 1);
        createAttendee("A1");
        createAttendee("A2");
        Registration registration = system.register("A1", "E1");
        assertThrows(EventFullException.class, () -> system.register("A2", "E1"));

        Registration canceled = system.cancelRegistration(registration.getRegistrationId());

        assertEquals(RegistrationStatus.CANCELED, canceled.getStatus());
        assertEquals(1, system.getRemainingCapacity("E1"));
        Registration replacement = system.register("A2", "E1");
        assertTrue(replacement.isActive());
    }

    /**
     * After canceling, the same attendee may register again.
     */
    @Test
    @DisplayName("attendee can re-register after canceling")
    public void testReRegisterAfterCancel() {
        createEvent("E1", 10);
        createAttendee("A1");
        Registration first = system.register("A1", "E1");
        system.cancelRegistration(first.getRegistrationId());

        Registration second = system.register("A1", "E1");

        assertTrue(second.isActive());
        assertNotEquals(first.getRegistrationId(), second.getRegistrationId());
        assertEquals(1, system.getAttendeesForEvent("E1").size());
    }

    /**
     * A registration can only be canceled once, and the spot is not freed
     * twice.
     */
    @Test
    @DisplayName("canceling a registration twice throws")
    public void testCancelRegistrationTwiceThrows() {
        createEvent("E1", 10);
        createAttendee("A1");
        Registration registration = system.register("A1", "E1");
        system.cancelRegistration(registration.getRegistrationId());

        assertThrows(RegistrationAlreadyCanceledException.class,
                () -> system.cancelRegistration(registration.getRegistrationId()));
        assertEquals(10, system.getRemainingCapacity("E1"));
    }

    /**
     * Canceling or retrieving an unknown registration throws.
     */
    @Test
    @DisplayName("unknown registration ID throws")
    public void testUnknownRegistrationThrows() {
        assertThrows(RegistrationNotFoundException.class, () -> system.cancelRegistration("REG-99"));
        assertThrows(RegistrationNotFoundException.class, () -> system.getRegistration("REG-99"));
    }

    /**
     * A registration can be canceled even after its event is closed, which
     * frees a spot but does not reopen the event.
     */
    @Test
    @DisplayName("cancel registration on a closed event keeps it closed")
    public void testCancelRegistrationOnClosedEvent() {
        createEvent("E1", 1);
        createAttendee("A1");
        createAttendee("A2");
        Registration registration = system.register("A1", "E1");
        system.closeEvent("E1");

        system.cancelRegistration(registration.getRegistrationId());

        assertEquals(1, system.getRemainingCapacity("E1"));
        assertThrows(EventNotOpenException.class, () -> system.register("A2", "E1"));
    }

    // ===== Queries =====

    /**
     * The attendee list for an event holds only active registrations, in the
     * order they registered.
     */
    @Test
    @DisplayName("getAttendeesForEvent lists active attendees in order")
    public void testGetAttendeesForEvent() {
        createEvent("E1", 10);
        createEvent("E2", 10);
        Attendee a1 = createAttendee("A1");
        createAttendee("A2");
        Attendee a3 = createAttendee("A3");
        system.register("A1", "E1");
        Registration toCancel = system.register("A2", "E1");
        system.register("A3", "E1");
        system.register("A2", "E2");
        system.cancelRegistration(toCancel.getRegistrationId());

        assertEquals(List.of(a1, a3), system.getAttendeesForEvent("E1"));
    }

    /**
     * An event with no registrations has an empty attendee list.
     */
    @Test
    @DisplayName("getAttendeesForEvent is empty with no registrations")
    public void testGetAttendeesForEventEmpty() {
        createEvent("E1", 10);
        assertTrue(system.getAttendeesForEvent("E1").isEmpty());
    }

    /**
     * The event list for an attendee holds only active registrations, in the
     * order they registered.
     */
    @Test
    @DisplayName("getEventsForAttendee lists active events in order")
    public void testGetEventsForAttendee() {
        Event e1 = createEvent("E1", 10);
        createEvent("E2", 10);
        Event e3 = createEvent("E3", 10);
        createAttendee("A1");
        createAttendee("A2");
        system.register("A1", "E1");
        Registration toCancel = system.register("A1", "E2");
        system.register("A1", "E3");
        system.register("A2", "E2");
        system.cancelRegistration(toCancel.getRegistrationId());

        assertEquals(List.of(e1, e3), system.getEventsForAttendee("A1"));
    }

    /**
     * An attendee with no registrations has an empty event list.
     */
    @Test
    @DisplayName("getEventsForAttendee is empty with no registrations")
    public void testGetEventsForAttendeeEmpty() {
        createAttendee("A1");
        assertTrue(system.getEventsForAttendee("A1").isEmpty());
    }

    /**
     * Queries for unknown IDs throw instead of returning an empty list, so a
     * typo is not mistaken for "nobody registered".
     */
    @Test
    @DisplayName("queries with unknown IDs throw")
    public void testQueriesWithUnknownIdsThrow() {
        assertThrows(EventNotFoundException.class, () -> system.getAttendeesForEvent("NOPE"));
        assertThrows(AttendeeNotFoundException.class, () -> system.getEventsForAttendee("NOPE"));
        assertThrows(EventNotFoundException.class, () -> system.getRemainingCapacity("NOPE"));
    }

    /**
     * Query results cannot be used to change the system's data.
     */
    @Test
    @DisplayName("query results are unmodifiable")
    public void testQueryResultsAreUnmodifiable() {
        createEvent("E1", 10);
        Attendee attendee = createAttendee("A1");
        system.register("A1", "E1");

        List<Attendee> attendees = system.getAttendeesForEvent("E1");
        List<Event> events = system.getEventsForAttendee("A1");

        assertThrows(UnsupportedOperationException.class, () -> attendees.add(attendee));
        assertThrows(UnsupportedOperationException.class, () -> events.clear());
    }

    // ===== Exception hierarchy =====

    /**
     * Every rule violation can be caught with the single base exception type.
     */
    @Test
    @DisplayName("rule violations share one base exception type")
    public void testExceptionsShareBaseType() {
        createEvent("E1", 10);
        assertThrows(EventRegistrationException.class, () -> createEvent("E1", 10));
        assertThrows(EventRegistrationException.class, () -> system.getEvent("NOPE"));
        assertThrows(EventRegistrationException.class, () -> system.register("NOPE", "E1"));
    }
}
