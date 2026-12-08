package org.howard.edu.lsp.project;

import java.util.regex.Pattern;

/**
 * An individual eligible to participate in university events.
 *
 * <p>Spec section 3.2: an attendee has a unique identifier, first name,
 * last name, and email address.</p>
 *
 * <p>Attendees are immutable: the spec has no requirement to change an
 * attendee, so every field is final and there are no setters.</p>
 */
public class Attendee {

    /**
     * A deliberately simple email format check: something, an "@", a domain,
     * a dot, and a suffix, with no spaces. Full email validation is out of
     * scope for this project.
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /** Unique identifier. */
    private final String attendeeId;
    /** First name. */
    private final String firstName;
    /** Last name. */
    private final String lastName;
    /** Email address, checked against EMAIL_PATTERN. */
    private final String email;

    /**
     * Creates a new attendee.
     *
     * @param attendeeId unique attendee identifier
     * @param firstName  first name
     * @param lastName   last name
     * @param email      email address, for example jane.doe@bison.howard.edu
     * @throws IllegalArgumentException if any value is null or blank, or the
     *                                  email is not in a valid format
     */
    public Attendee(String attendeeId, String firstName, String lastName, String email) {
        this.attendeeId = Validation.requireNonBlank(attendeeId, "attendeeId");
        this.firstName = Validation.requireNonBlank(firstName, "firstName");
        this.lastName = Validation.requireNonBlank(lastName, "lastName");
        this.email = requireValidEmail(email);
    }

    /**
     * Returns the unique attendee identifier.
     *
     * @return the attendee identifier
     */
    public String getAttendeeId() {
        return attendeeId;
    }

    /**
     * Returns the attendee's first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the attendee's last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the attendee's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Checks that an email address is present and in a valid format.
     *
     * @param candidate the email address to check
     * @return the email address, unchanged
     * @throws IllegalArgumentException if the address is null, blank, or
     *                                  not in a valid format
     */
    private static String requireValidEmail(String candidate) {
        Validation.requireNonBlank(candidate, "email");
        if (!EMAIL_PATTERN.matcher(candidate).matches()) {
            throw new IllegalArgumentException("email is not a valid email address: " + candidate);
        }
        return candidate;
    }
}
