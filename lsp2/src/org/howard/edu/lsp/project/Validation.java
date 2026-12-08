package org.howard.edu.lsp.project;

/**
 * Shared argument checks used by the domain classes.
 *
 * <p>Invalid arguments (null, blank, or out-of-range values) are programming
 * errors rather than business-rule violations, so they are reported with the
 * standard {@link IllegalArgumentException}. Business-rule violations use the
 * custom exceptions in the {@code exceptions} package.</p>
 *
 * <p>This class is package-private: it is an internal detail of the project
 * package and not part of its public API.</p>
 */
final class Validation {

    /**
     * Prevents instantiation; this class only holds static helpers.
     */
    private Validation() {
    }

    /**
     * Checks that a string is neither null nor blank.
     *
     * @param value     the value to check
     * @param fieldName the field name to use in the error message
     * @return the value, unchanged, so the call can be used in an assignment
     * @throws IllegalArgumentException if the value is null or blank
     */
    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
    }

    /**
     * Checks that a value is not null.
     *
     * @param <T>       the type of the value
     * @param value     the value to check
     * @param fieldName the field name to use in the error message
     * @return the value, unchanged, so the call can be used in an assignment
     * @throws IllegalArgumentException if the value is null
     */
    static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        return value;
    }

    /**
     * Checks that a number is greater than zero.
     *
     * @param value     the value to check
     * @param fieldName the field name to use in the error message
     * @return the value, unchanged, so the call can be used in an assignment
     * @throws IllegalArgumentException if the value is zero or negative
     */
    static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
        return value;
    }
}
