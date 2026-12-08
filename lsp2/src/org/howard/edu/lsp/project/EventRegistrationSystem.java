package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.howard.edu.lsp.project.exceptions.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exceptions.DuplicateAttendeeException;
import org.howard.edu.lsp.project.exceptions.DuplicateEventException;
import org.howard.edu.lsp.project.exceptions.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exceptions.EventFullException;
import org.howard.edu.lsp.project.exceptions.EventNotFoundException;
import org.howard.edu.lsp.project.exceptions.EventNotOpenException;
import org.howard.edu.lsp.project.exceptions.InvalidEventStateException;
import org.howard.edu.lsp.project.exceptions.RegistrationAlreadyCanceledException;
import org.howard.edu.lsp.project.exceptions.RegistrationNotFoundException;

/**
 * Manages events, attendees, and registrations for Howard University
 * Student Affairs. This class is the entry point to the application: every
 * operation in spec section 4 is a public method here.
 *
 * <p>Business rules enforced (spec section 5):</p>
 * <ul>
 *   <li>No duplicate event identifiers</li>
 *   <li>No duplicate attendee identifiers</li>
 *   <li>No attendee registers more than once for the same event</li>
 *   <li>Event capacity is never exceeded</li>
 *   <li>CLOSED and CANCELED events accept no new registrations</li>
 *   <li>Canceling a registration frees up capacity</li>
 * </ul>
 *
 * <p>The number of attendees in an event is always counted from the
 * registrations themselves rather than kept in a separate counter, so it can
 * never drift out of step with them.</p>
 *
 * <p>The current time comes from an injected {@link Clock}. Production code
 * uses the system clock; tests pass a fixed clock so time-based rules, such
 * as "only modify an event before its date", give repeatable results.</p>
 */
public class EventRegistrationSystem {

    /** Prefix for generated registration identifiers, for example "REG-1". */
    private static final String REGISTRATION_ID_PREFIX = "REG-";

    /**
     * All events, keyed by event ID. A LinkedHashMap gives fast lookup by ID
     * and remembers insertion order, so results come back in creation order.
     */
    private final Map<String, Event> events = new LinkedHashMap<>();
    /** All attendees, keyed by attendee ID. */
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();
    /** All registrations, including canceled ones, keyed by registration ID. */
    private final Map<String, Registration> registrations = new LinkedHashMap<>();

    /** Source of the current time; fixed in tests. */
    private final Clock clock;
    /** Number used for the next generated registration ID. */
    private int nextRegistrationNumber = 1;

    /**
     * Creates an empty system that uses the system clock.
     */
    public EventRegistrationSystem() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Creates an empty system that reads the current time from the given
     * clock. Tests use this to control time.
     *
     * @param clock the clock to read the current time from
     * @throws IllegalArgumentException if clock is null
     */
    public EventRegistrationSystem(Clock clock) {
        this.clock = Validation.requireNonNull(clock, "clock");
    }

    // ===== Events =====

    /**
     * Creates a new OPEN event.
     *
     * @param eventId     unique event identifier
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum number of attendees; must be at least 1
     * @return the new event
     * @throws IllegalArgumentException if any argument is invalid
     * @throws DuplicateEventException  if an event with this ID already exists
     */
    public Event createEvent(String eventId, String name, String description, String location,
                             LocalDateTime dateTime, int capacity) {
        Event event = new Event(eventId, name, description, location, dateTime, capacity);
        if (events.containsKey(eventId)) {
            throw new DuplicateEventException(eventId);
        }
        events.put(eventId, event);
        return event;
    }

    /**
     * Returns the event with the given identifier.
     *
     * @param eventId the event identifier
     * @return the event
     * @throws EventNotFoundException if no event has this identifier
     */
    public Event getEvent(String eventId) {
        Event event = events.get(eventId);
        if (event == null) {
            throw new EventNotFoundException(eventId);
        }
        return event;
    }

    /**
     * Returns every event, in the order they were created.
     *
     * @return an unmodifiable list of all events
     */
    public List<Event> getAllEvents() {
        return List.copyOf(events.values());
    }

    /**
     * Modifies an event's details. Allowed only before the event's date and
     * time. The new capacity cannot be lower than the number of attendees
     * already registered, because that would exceed capacity.
     *
     * @param eventId     the event to modify
     * @param name        the new name
     * @param description the new description
     * @param location    the new location
     * @param dateTime    the new date and time
     * @param capacity    the new maximum capacity; must be at least 1
     * @return the updated event
     * @throws EventNotFoundException      if no event has this identifier
     * @throws InvalidEventStateException  if the event's date has arrived, or
     *                                     the new capacity is lower than the
     *                                     number of active registrations
     * @throws IllegalArgumentException    if any new value is invalid
     */
    public Event updateEvent(String eventId, String name, String description, String location,
                             LocalDateTime dateTime, int capacity) {
        Event event = getEvent(eventId);
        if (event.hasStarted(now())) {
            throw new InvalidEventStateException(
                    "Event '" + eventId + "' can no longer be modified because its date has arrived");
        }
        Validation.requirePositive(capacity, "capacity");
        int activeCount = countActiveRegistrations(event);
        if (capacity < activeCount) {
            throw new InvalidEventStateException("Event '" + eventId + "' already has " + activeCount
                    + " registered attendees; capacity cannot be lowered to " + capacity);
        }
        event.updateDetails(name, description, location, dateTime, capacity);
        return event;
    }

    /**
     * Closes an event so it accepts no further registrations.
     *
     * @param eventId the event to close
     * @return the closed event
     * @throws EventNotFoundException     if no event has this identifier
     * @throws InvalidEventStateException if the event is not OPEN
     */
    public Event closeEvent(String eventId) {
        Event event = getEvent(eventId);
        event.close();
        return event;
    }

    /**
     * Cancels an event. A canceled event accepts no registrations.
     *
     * @param eventId the event to cancel
     * @return the canceled event
     * @throws EventNotFoundException     if no event has this identifier
     * @throws InvalidEventStateException if the event is already CANCELED
     */
    public Event cancelEvent(String eventId) {
        Event event = getEvent(eventId);
        event.cancel();
        return event;
    }

    // ===== Attendees =====

    /**
     * Creates a new attendee record.
     *
     * @param attendeeId unique attendee identifier
     * @param firstName  first name
     * @param lastName   last name
     * @param email      email address
     * @return the new attendee
     * @throws IllegalArgumentException   if any argument is invalid
     * @throws DuplicateAttendeeException if an attendee with this ID already exists
     */
    public Attendee createAttendee(String attendeeId, String firstName, String lastName, String email) {
        Attendee attendee = new Attendee(attendeeId, firstName, lastName, email);
        if (attendees.containsKey(attendeeId)) {
            throw new DuplicateAttendeeException(attendeeId);
        }
        attendees.put(attendeeId, attendee);
        return attendee;
    }

    /**
     * Returns the attendee with the given identifier.
     *
     * @param attendeeId the attendee identifier
     * @return the attendee
     * @throws AttendeeNotFoundException if no attendee has this identifier
     */
    public Attendee getAttendee(String attendeeId) {
        Attendee attendee = attendees.get(attendeeId);
        if (attendee == null) {
            throw new AttendeeNotFoundException(attendeeId);
        }
        return attendee;
    }

    // ===== Registrations =====

    /**
     * Registers an attendee for an event. This succeeds only when the
     * attendee exists, the event exists, the event is OPEN, the attendee is
     * not already registered, and the event has room.
     *
     * @param attendeeId the attendee to register
     * @param eventId    the event to register for
     * @return the new ACTIVE registration
     * @throws AttendeeNotFoundException      if the attendee does not exist
     * @throws EventNotFoundException         if the event does not exist
     * @throws EventNotOpenException          if the event is CLOSED or CANCELED
     * @throws DuplicateRegistrationException if the attendee is already registered
     * @throws EventFullException             if the event is at capacity
     */
    public Registration register(String attendeeId, String eventId) {
        Attendee attendee = getAttendee(attendeeId);
        Event event = getEvent(eventId);
        if (!event.isOpen()) {
            throw new EventNotOpenException(eventId, event.getStatus().name());
        }
        if (isRegistered(attendee, event)) {
            throw new DuplicateRegistrationException(attendeeId, eventId);
        }
        if (countActiveRegistrations(event) >= event.getCapacity()) {
            throw new EventFullException(eventId);
        }
        Registration registration = new Registration(nextRegistrationId(), attendee, event, now());
        registrations.put(registration.getRegistrationId(), registration);
        return registration;
    }

    /**
     * Returns the registration with the given identifier.
     *
     * @param registrationId the registration identifier
     * @return the registration
     * @throws RegistrationNotFoundException if no registration has this identifier
     */
    public Registration getRegistration(String registrationId) {
        Registration registration = registrations.get(registrationId);
        if (registration == null) {
            throw new RegistrationNotFoundException(registrationId);
        }
        return registration;
    }

    /**
     * Cancels a registration. Its spot in the event becomes available again.
     *
     * @param registrationId the registration to cancel
     * @return the canceled registration
     * @throws RegistrationNotFoundException        if no registration has this identifier
     * @throws RegistrationAlreadyCanceledException if it is already canceled
     */
    public Registration cancelRegistration(String registrationId) {
        Registration registration = getRegistration(registrationId);
        registration.cancel();
        return registration;
    }

    // ===== Queries =====

    /**
     * Lists the attendees with an ACTIVE registration for an event, in the
     * order they registered.
     *
     * @param eventId the event
     * @return an unmodifiable list of registered attendees; empty if none
     * @throws EventNotFoundException if the event does not exist
     */
    public List<Attendee> getAttendeesForEvent(String eventId) {
        Event event = getEvent(eventId);
        return registrations.values().stream()
                .filter(registration -> registration.isActive() && registration.getEvent() == event)
                .map(Registration::getAttendee)
                .toList();
    }

    /**
     * Lists the events an attendee holds an ACTIVE registration for, in the
     * order they registered.
     *
     * @param attendeeId the attendee
     * @return an unmodifiable list of events; empty if none
     * @throws AttendeeNotFoundException if the attendee does not exist
     */
    public List<Event> getEventsForAttendee(String attendeeId) {
        Attendee attendee = getAttendee(attendeeId);
        return registrations.values().stream()
                .filter(registration -> registration.isActive() && registration.getAttendee() == attendee)
                .map(Registration::getEvent)
                .toList();
    }

    /**
     * Returns how many spots are still free in an event.
     *
     * @param eventId the event
     * @return capacity minus the number of active registrations
     * @throws EventNotFoundException if the event does not exist
     */
    public int getRemainingCapacity(String eventId) {
        Event event = getEvent(eventId);
        return event.getCapacity() - countActiveRegistrations(event);
    }

    // ===== Private helpers =====

    /**
     * Counts the ACTIVE registrations for an event.
     *
     * @param event the event
     * @return the number of attendees currently holding a spot
     */
    private int countActiveRegistrations(Event event) {
        return (int) registrations.values().stream()
                .filter(registration -> registration.isActive() && registration.getEvent() == event)
                .count();
    }

    /**
     * Reports whether an attendee holds an ACTIVE registration for an event.
     * Canceled registrations do not count, so an attendee can re-register
     * after canceling.
     *
     * @param attendee the attendee
     * @param event    the event
     * @return true if an active registration links them
     */
    private boolean isRegistered(Attendee attendee, Event event) {
        return registrations.values().stream()
                .anyMatch(registration -> registration.isActive()
                        && registration.getAttendee() == attendee
                        && registration.getEvent() == event);
    }

    /**
     * Generates the next registration identifier: "REG-1", "REG-2", and so
     * on. Identifiers are never reused, even after a cancellation.
     *
     * @return a new, unique registration identifier
     */
    private String nextRegistrationId() {
        String id = REGISTRATION_ID_PREFIX + nextRegistrationNumber;
        nextRegistrationNumber++;
        return id;
    }

    /**
     * Returns the current date and time from the system's clock.
     *
     * @return the current date and time
     */
    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
