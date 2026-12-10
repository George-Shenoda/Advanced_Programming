// 6. InvalidInputException.java
package com.sportsclub.exceptions;

/**
 * Checked exception thrown when user input or model field values
 * fail validation rules (e.g., empty names, invalid emails, or negative numbers).
 */
public class InvalidInputException extends Exception {

    /**
     * Constructs a new {@code InvalidInputException} with the specified detail message.
     *
     * @param message the detail message explaining the validation failure
     */
    public InvalidInputException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code InvalidInputException} with the specified detail message and cause.
     *
     * @param message the detail message explaining the validation failure
     * @param cause   the underlying cause of the exception
     */
    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}