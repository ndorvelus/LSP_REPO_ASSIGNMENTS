package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for {@link Attendee}: construction and argument validation.
 */
public class AttendeeTest {

    /**
     * A new attendee keeps every value it was given.
     */
    @Test
    @DisplayName("constructor stores every field")
    public void testConstructorStoresFields() {
        Attendee attendee = new Attendee("A1", "Jane", "Doe", "jane.doe@bison.howard.edu");

        assertEquals("A1", attendee.getAttendeeId());
        assertEquals("Jane", attendee.getFirstName());
        assertEquals("Doe", attendee.getLastName());
        assertEquals("jane.doe@bison.howard.edu", attendee.getEmail());
    }

    /**
     * Null, empty, and blank identifiers are rejected.
     *
     * @param badId the invalid identifier under test
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("null or blank attendee ID is rejected")
    public void testBadIdIsRejected(String badId) {
        assertThrows(IllegalArgumentException.class,
                () -> new Attendee(badId, "Jane", "Doe", "jane@howard.edu"));
    }

    /**
     * Null and blank names are rejected.
     */
    @Test
    @DisplayName("null or blank names are rejected")
    public void testBadNamesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", null, "Doe", "jane@howard.edu"));
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", " ", "Doe", "jane@howard.edu"));
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", "Jane", null, "jane@howard.edu"));
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", "Jane", "", "jane@howard.edu"));
    }

    /**
     * Malformed email addresses are rejected.
     *
     * @param badEmail the invalid email address under test
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "janedoe", "jane@", "@howard.edu", "jane@howard", "jane doe@howard.edu",
            "jane@@howard.edu"})
    @DisplayName("malformed email is rejected")
    public void testBadEmailIsRejected(String badEmail) {
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", "Jane", "Doe", badEmail));
    }

    /**
     * Well-formed email addresses, including subdomains and plus signs, are
     * accepted.
     *
     * @param goodEmail the valid email address under test
     */
    @ParameterizedTest
    @ValueSource(strings = {"j@h.edu", "jane.doe@bison.howard.edu", "jane+events@howard.edu"})
    @DisplayName("well-formed email is accepted")
    public void testGoodEmailIsAccepted(String goodEmail) {
        Attendee attendee = new Attendee("A1", "Jane", "Doe", goodEmail);
        assertEquals(goodEmail, attendee.getEmail());
    }
}
