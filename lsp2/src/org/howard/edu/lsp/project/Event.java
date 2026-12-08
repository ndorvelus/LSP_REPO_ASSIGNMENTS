package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exceptions.InvalidEventStateException;

/**
 * A university-sponsored activity that attendees may register to attend.
 *
 * <p>Spec section 3.1: an event has a unique identifier, name, description,
 * location, date and time, maximum attendee capacity, and a current status.</p>
 *
 * <p>Anyone may read an event through its getters, but only classes in this
 * package (in practice {@link EventRegistrationSystem}) can change it. That
 * keeps every change going through the system, which enforces the rules that
 * need information the event does not have, such as the current time and how
 * many attendees are registered.</p>
 *
 * <p>The event does enforce its own status rules: it alone knows which status
 * changes are legal.</p>
 */
public class Event {

    /** Unique identifier; never changes after creation. */
    private final String eventId;
    /** Event name. */
    private String name;
    /** Event description. */
    private String description;
    /** Where the event takes place. */
    private String location;
    /** When the event takes place. */
    private LocalDateTime dateTime;
    /** Maximum number of attendees; always at least 1. */
    private int capacity;
    /** Current status: OPEN, CLOSED, or CANCELED. */
    private EventStatus status;

    /**
     * Creates a new event with status {@link EventStatus#OPEN}.
     *
     * @param eventId     unique event identifier
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum number of attendees; must be at least 1
     * @throws IllegalArgumentException if any text value is null or blank,
     *                                  dateTime is null, or capacity is not positive
     */
    public Event(String eventId, String name, String description, String location,
                 LocalDateTime dateTime, int capacity) {
        this.eventId = Validation.requireNonBlank(eventId, "eventId");
        applyDetails(name, description, location, dateTime, capacity);
        this.status = EventStatus.OPEN;
    }

    /**
     * Returns the unique event identifier.
     *
     * @return the event identifier
     */
    public String getEventId() {
        return eventId;
    }

    /**
     * Returns the event name.
     *
     * @return the event name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the event description.
     *
     * @return the event description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the event location.
     *
     * @return the event location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns the date and time the event takes place.
     *
     * @return the event date and time
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Returns the maximum number of attendees.
     *
     * @return the maximum attendee capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the event's current status.
     *
     * @return the current status
     */
    public EventStatus getStatus() {
        return status;
    }

    /**
     * Reports whether the event is accepting new registrations.
     *
     * @return true if the status is {@link EventStatus#OPEN}
     */
    public boolean isOpen() {
        return status == EventStatus.OPEN;
    }

    /**
     * Reports whether the event's date and time has arrived. An event that
     * starts at exactly {@code now} counts as started.
     *
     * @param now the current date and time
     * @return true if {@code now} is on or after the event's date and time
     * @throws IllegalArgumentException if now is null
     */
    public boolean hasStarted(LocalDateTime now) {
        Validation.requireNonNull(now, "now");
        return !now.isBefore(dateTime);
    }

    /**
     * Replaces the event's modifiable details. The identifier and status are
     * not changed. If any argument is invalid, nothing is changed.
     *
     * <p>Package-private: {@link EventRegistrationSystem} must check the event
     * date and the registration count before calling it.</p>
     *
     * @param newName        the new name
     * @param newDescription the new description
     * @param newLocation    the new location
     * @param newDateTime    the new date and time
     * @param newCapacity    the new maximum capacity; must be at least 1
     * @throws IllegalArgumentException if any argument is invalid
     */
    void updateDetails(String newName, String newDescription, String newLocation,
                       LocalDateTime newDateTime, int newCapacity) {
        applyDetails(newName, newDescription, newLocation, newDateTime, newCapacity);
    }

    /**
     * Closes the event so it accepts no further registrations. Existing
     * registrations stay in place.
     *
     * @throws InvalidEventStateException if the event is not OPEN
     */
    void close() {
        if (status != EventStatus.OPEN) {
            throw new InvalidEventStateException(
                    "Event '" + eventId + "' is " + status + "; only OPEN events can be closed");
        }
        status = EventStatus.CLOSED;
    }

    /**
     * Cancels the event. Both OPEN and CLOSED events can be canceled.
     *
     * @throws InvalidEventStateException if the event is already CANCELED
     */
    void cancel() {
        if (status == EventStatus.CANCELED) {
            throw new InvalidEventStateException("Event '" + eventId + "' is already canceled");
        }
        status = EventStatus.CANCELED;
    }

    /**
     * Validates every detail first and only then assigns them, so a bad
     * argument never leaves the event half-updated. Shared by the constructor
     * and {@link #updateDetails}.
     *
     * @param newName        the name
     * @param newDescription the description
     * @param newLocation    the location
     * @param newDateTime    the date and time
     * @param newCapacity    the maximum capacity
     * @throws IllegalArgumentException if any argument is invalid
     */
    private void applyDetails(String newName, String newDescription, String newLocation,
                              LocalDateTime newDateTime, int newCapacity) {
        Validation.requireNonBlank(newName, "name");
        Validation.requireNonBlank(newDescription, "description");
        Validation.requireNonBlank(newLocation, "location");
        Validation.requireNonNull(newDateTime, "dateTime");
        Validation.requirePositive(newCapacity, "capacity");

        this.name = newName;
        this.description = newDescription;
        this.location = newLocation;
        this.dateTime = newDateTime;
        this.capacity = newCapacity;
    }
}
