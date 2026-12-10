package com.sportsclub.exceptions;

/**
 * Checked exception thrown when attempting to add or register an entity
 * with an identifier that already exists in the system.
 */
public class DuplicateIdException extends Exception {

    /**
     * Constructs a new {@code DuplicateIdException} with the specified detail message.
     *
     * @param message the detail message explaining the duplicate identifier conflict
     */
    public DuplicateIdException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code DuplicateIdException} with the specified detail message and cause.
     *
     * @param message the detail message explaining the duplicate identifier conflict
     * @param cause   the underlying cause of the exception
     */
    public DuplicateIdException(String message, Throwable cause) {
        super(message, cause);
    }
}