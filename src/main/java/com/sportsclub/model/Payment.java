package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.interfaces.Payable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Abstract base class holding shared data, validation, and receipt generation
 * for all payment types (e.g., {@link CashPayment} and {@link CardPayment}).
 */
public abstract class Payment implements Payable, Comparable<Payment> {

    private static final DateTimeFormatter RECEIPT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final String paymentId;
    private final LocalDateTime paymentDate;
    private int memberId;
    private String memberName;
    private String itemDescription;
    private double originalAmount;
    private double discountPercent;
    private String status = "PENDING";

    /**
     * Constructs a new {@code Payment} after validating all fields.
     *
     * @param memberId        positive identifier of the paying member
     * @param memberName      full name of the paying member (must not be blank)
     * @param itemDescription activity or subscription description (must not be blank)
     * @param originalAmount  base amount in EGP (must be finite and greater than 0)
     * @param discountPercent discount percentage in {@code [0, 100)} (e.g., {@code 20.0} for 20%)
     * @throws InvalidInputException if any argument fails validation
     */
    protected Payment(int memberId, String memberName, String itemDescription,
                      double originalAmount, double discountPercent) throws InvalidInputException {
        this.paymentId = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        this.paymentDate = LocalDateTime.now();
        setMemberId(memberId);
        setMemberName(memberName);
        setItemDescription(itemDescription);
        setOriginalAmount(originalAmount);
        setDiscountPercent(discountPercent);
    }

    @Override
    public final double getFinalAmount() {
        return originalAmount * (1.0 - discountPercent / 100.0);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public int getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public double getOriginalAmount() {
        return originalAmount;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public final void setMemberId(int memberId) throws InvalidInputException {
        if (memberId <= 0) {
            throw new InvalidInputException("Member ID must be greater than 0.");
        }
        this.memberId = memberId;
    }

    public final void setMemberName(String memberName) throws InvalidInputException {
        if (memberName == null || memberName.isBlank()) {
            throw new InvalidInputException("Member name is required.");
        }
        this.memberName = memberName.trim();
    }

    public final void setItemDescription(String itemDescription) throws InvalidInputException {
        if (itemDescription == null || itemDescription.isBlank()) {
            throw new InvalidInputException("Activity or subscription is required.");
        }
        this.itemDescription = itemDescription.trim();
    }

    public final void setOriginalAmount(double originalAmount) throws InvalidInputException {
        if (!Double.isFinite(originalAmount) || originalAmount <= 0) {
            throw new InvalidInputException("Amount must be greater than zero.");
        }
        this.originalAmount = originalAmount;
    }

    public final void setDiscountPercent(double discountPercent) throws InvalidInputException {
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent >= 100) {
            throw new InvalidInputException("Discount must be at least 0% and less than 100%.");
        }
        this.discountPercent = discountPercent;
    }

    protected void markPaid() {
        this.status = "PAID";
    }

    protected boolean isPaid() {
        return "PAID".equals(status);
    }

    /**
     * Returns a display label describing the payment method (e.g., {@code "Cash"}).
     *
     * @return payment method description
     */
    public abstract String getPaymentMethod();

    @Override
    public String generateReceipt() {
        double finalAmount = getFinalAmount();
        return String.format(Locale.US, """
                ========== SPORTS CLUB RECEIPT ==========
                Receipt / Payment ID: %s
                Date: %s
                Member ID: #%d
                Member: %s
                For: %s
                Original amount: %.2f EGP
                Discount (%.2f%%): -%.2f EGP
                FINAL AMOUNT: %.2f EGP
                Payment method: %s
                Status: %s
                =========================================
                Thank you for choosing our sports club!""",
                paymentId,
                paymentDate.format(RECEIPT_DATE_FORMAT),
                memberId,
                memberName,
                itemDescription,
                originalAmount,
                discountPercent,
                originalAmount - finalAmount,
                finalAmount,
                getPaymentMethod(),
                status);
    }

    @Override
    public int compareTo(Payment other) {
        if (other == null) {
            return 1;
        }
        int dateCompare = this.paymentDate.compareTo(other.paymentDate);
        return (dateCompare != 0) ? dateCompare : this.paymentId.compareTo(other.paymentId);
    }

    @Override
    public String toString() {
        return "[" + paymentId + "] #" + memberId + " " + memberName
                + " | " + String.format(Locale.US, "%.2f EGP", getFinalAmount())
                + " | " + getPaymentMethod() + " (" + status + ")";
    }
}