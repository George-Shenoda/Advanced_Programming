package com.sportsclub.exceptions;

/**
 * Checked exception thrown when attempting to book a spot in a sports activity
 * that has already reached its maximum capacity.
 */
public class ActivityFullException extends Exception {

    /**
     * Constructs a new {@code ActivityFullException} with the specified detail message.
     *
     * @param message the detail message explaining why the booking could not be completed
     */
    public ActivityFullException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code ActivityFullException} with the specified detail message and cause.
     *
     * @param message the detail message explaining why the booking could not be completed
     * @param cause   the underlying cause of the exception
     */
    public ActivityFullException(String message, Throwable cause) {
        super(message, cause);
    }
}