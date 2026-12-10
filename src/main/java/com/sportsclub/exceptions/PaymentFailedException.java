package com.sportsclub.exceptions;

/**
 * Checked exception thrown when a payment cannot be processed or completed
 * (e.g., non-positive final amount, already-paid transaction, or payment failure).
 */
public class PaymentFailedException extends Exception {

    /**
     * Constructs a new {@code PaymentFailedException} with the specified detail message.
     *
     * @param message the detail message explaining why the payment failed
     */
    public PaymentFailedException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code PaymentFailedException} with the specified detail message and cause.
     *
     * @param message the detail message explaining why the payment failed
     * @param cause   the underlying cause of the exception
     */
    public PaymentFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}