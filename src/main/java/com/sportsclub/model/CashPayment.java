package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;

/**
 * Represents a cash payment recorded at the club desk, tracking the cash
 * received and calculating any change due to the member.
 */
public class CashPayment extends Payment {

    private double cashReceived;

    /**
     * Constructs a new {@code CashPayment} after validating all payment fields
     * and verifying that the cash received covers the final amount.
     *
     * @param memberId        positive identifier of the paying member
     * @param memberName      full name of the paying member
     * @param itemDescription activity or subscription description
     * @param originalAmount  base amount in EGP (greater than 0)
     * @param discountPercent discount percentage in {@code [0, 100)}
     * @param cashReceived    cash handed over by the member (must be at least the final amount)
     * @throws InvalidInputException if any field or cash amount fails validation
     */
    public CashPayment(int memberId, String memberName, String itemDescription,
                       double originalAmount, double discountPercent,
                       double cashReceived) throws InvalidInputException {
        super(memberId, memberName, itemDescription, originalAmount, discountPercent);
        setCashReceived(cashReceived);
    }

    public double getCashReceived() {
        return cashReceived;
    }

    public final void setCashReceived(double cashReceived) throws InvalidInputException {
        if (!Double.isFinite(cashReceived) || cashReceived < getFinalAmount()) {
            throw new InvalidInputException("Cash received must be at least the final amount.");
        }
        this.cashReceived = cashReceived;
    }

    /**
     * Returns the change to return to the member.
     *
     * @return difference between cash received and the final amount
     */
    public double getChange() {
        return Math.max(0.0, cashReceived - getFinalAmount());
    }

    @Override
    public void processPayment() throws PaymentFailedException {
        if (isPaid()) {
            throw new PaymentFailedException("This payment has already been processed.");
        }
        if (getFinalAmount() <= 0) {
            throw new PaymentFailedException("The payment amount must be greater than zero.");
        }
        markPaid();
    }

    @Override
    public String getPaymentMethod() {
        return "Cash";
    }
}