package com.sportsclub.exceptions;

/**
 * Checked exception thrown when a requested entity (such as a member, coach,
 * activity, schedule, or payment) cannot be found by its identifier.
 */
public class EntityNotFoundException extends Exception {

    /**
     * Constructs a new {@code EntityNotFoundException} with the specified detail message.
     *
     * @param message the detail message explaining which entity could not be found
     */
    public EntityNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code EntityNotFoundException} with the specified detail message and cause.
     *
     * @param message the detail message explaining which entity could not be found
     * @param cause   the underlying cause of the exception
     */
    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}