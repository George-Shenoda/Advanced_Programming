package com.sportsclub.service;

import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;
import com.sportsclub.model.Payment;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordinates payment processing and maintains the in-memory history
 * of all completed club payments.
 */
public class PaymentManager {

    private final List<Payment> paymentHistory = new ArrayList<>();

    /**
     * Processes the given payment and prepends it to the payment history (newest first).
     *
     * @param payment the payment instance to process
     * @throws InvalidInputException  if {@code payment} is {@code null}
     * @throws PaymentFailedException if processing the payment fails
     */
    public synchronized void processAndRecord(Payment payment)
            throws InvalidInputException, PaymentFailedException {
        if (payment == null) {
            throw new InvalidInputException("Payment cannot be null.");
        }
        payment.processPayment();
        paymentHistory.add(0, payment);
    }

    /**
     * Returns an unmodifiable snapshot of all recorded payments (newest first).
     *
     * @return unmodifiable list of completed payments
     */
    public synchronized List<Payment> getPaymentHistory() {
        return Collections.unmodifiableList(new ArrayList<>(paymentHistory));
    }

    /**
     * Returns all recorded payments belonging to a specific member.
     *
     * @param memberId positive identifier of the member
     * @return a new {@link ArrayList} of matching payments
     */
    public synchronized ArrayList<Payment> getPaymentsByMember(int memberId) {
        ArrayList<Payment> result = new ArrayList<>();
        for (Payment payment : paymentHistory) {
            if (payment.getMemberId() == memberId) {
                result.add(payment);
            }
        }
        return result;
    }

    /**
     * Finds a recorded payment by its receipt/payment ID (case-insensitive).
     *
     * @param paymentId the receipt identifier to look up
     * @return the matching {@link Payment}
     * @throws EntityNotFoundException if no payment matches the given ID
     */
    public synchronized Payment findPaymentById(String paymentId) throws EntityNotFoundException {
        if (paymentId != null && !paymentId.isBlank()) {
            String target = paymentId.trim();
            for (Payment payment : paymentHistory) {
                if (payment.getPaymentId().equalsIgnoreCase(target)) {
                    return payment;
                }
            }
        }
        throw new EntityNotFoundException("Payment not found with ID: " + paymentId);
    }

    /**
     * Returns a copy of the payment history sorted using {@link GenericSorter}.
     *
     * @return a new sorted {@link ArrayList} of payments
     */
    public synchronized ArrayList<Payment> getSortedPayments() {
        ArrayList<Payment> copy = new ArrayList<>(paymentHistory);
        GenericSorter.sort(copy);
        return copy;
    }

    /**
     * Calculates the total revenue collected across all recorded payments.
     *
     * @return sum of final amounts in EGP
     */
    public synchronized double getTotalCollected() {
        return paymentHistory.stream().mapToDouble(Payment::getFinalAmount).sum();
    }

    /**
     * Returns the total number of recorded payments.
     *
     * @return payment count
     */
    public synchronized int getPaymentCount() {
        return paymentHistory.size();
    }
}