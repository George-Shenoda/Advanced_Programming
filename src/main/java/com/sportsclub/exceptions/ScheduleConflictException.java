package com.sportsclub.exceptions;

/**
 * Checked exception thrown when adding or updating a session schedule creates
 * an overlapping time conflict at the same location or for the same coach.
 */
public class ScheduleConflictException extends Exception {

    /**
     * Constructs a new {@code ScheduleConflictException} with the specified detail message.
     *
     * @param message the detail message explaining the scheduling conflict
     */
    public ScheduleConflictException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code ScheduleConflictException} with the specified detail message and cause.
     *
     * @param message the detail message explaining the scheduling conflict
     * @param cause   the underlying cause of the exception
     */
    public ScheduleConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}