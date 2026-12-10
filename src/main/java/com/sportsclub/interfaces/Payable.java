package com.sportsclub.interfaces;

import com.sportsclub.exceptions.PaymentFailedException;

/**
 * Defines payment processing and receipt generation behavior for all
 * supported payment types in the sports club.
 */
public interface Payable {

    /**
     * Executes and finalizes the payment transaction.
     *
     * @throws PaymentFailedException if the payment cannot be processed
     */
    void processPayment() throws PaymentFailedException;

    /**
     * Returns the final payable amount in EGP after applying any discounts.
     *
     * @return final amount due
     */
    double getFinalAmount();

    /**
     * Generates a formatted text receipt summarizing the payment details.
     *
     * @return formatted receipt string
     */
    String generateReceipt();
}