package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;

/**
 * Represents a simulated card payment with local format validation only
 * (no external bank gateway is connected). Stores only the cardholder name
 * and the last four digits of the card number.
 */
public class CardPayment extends Payment {

    private String cardHolder;
    private String lastFourDigits;

    /**
     * Constructs a new {@code CardPayment} after validating payment and card details.
     *
     * @param memberId        positive identifier of the paying member
     * @param memberName      full name of the paying member
     * @param itemDescription activity or subscription description
     * @param originalAmount  base amount in EGP (greater than 0)
     * @param discountPercent discount percentage in {@code [0, 100)}
     * @param cardHolder      name printed on the card (must not be blank)
     * @param cardNumber      card number containing 12–19 digits (spaces or hyphens allowed)
     * @param cvv             3- or 4-digit security code (validated only, never stored)
     * @throws InvalidInputException if any payment or card field fails validation
     */
    public CardPayment(int memberId, String memberName, String itemDescription,
                       double originalAmount, double discountPercent,
                       String cardHolder, String cardNumber, String cvv) throws InvalidInputException {
        super(memberId, memberName, itemDescription, originalAmount, discountPercent);
        setCardHolder(cardHolder);
        setCardNumber(cardNumber);
        validateCvv(cvv);
    }

    public String getCardHolder() {
        return cardHolder;
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    public final void setCardHolder(String cardHolder) throws InvalidInputException {
        if (cardHolder == null || cardHolder.isBlank()) {
            throw new InvalidInputException("Cardholder name is required.");
        }
        this.cardHolder = cardHolder.trim();
    }

    public final void setCardNumber(String cardNumber) throws InvalidInputException {
        String digits = (cardNumber == null) ? "" : cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{12,19}")) {
            throw new InvalidInputException("Enter a valid card number (12–19 digits).");
        }
        this.lastFourDigits = digits.substring(digits.length() - 4);
    }

    private static void validateCvv(String cvv) throws InvalidInputException {
        if (cvv == null || !cvv.matches("\\d{3,4}")) {
            throw new InvalidInputException("Enter a valid 3- or 4-digit CVV.");
        }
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
        return "Card ending " + lastFourDigits;
    }
}