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
    private final int memberId;
    private final String memberName;
    private final String itemDescription;
    private final double originalAmount;
    private final double discountPercent;
    private final double finalAmount;
    private final LocalDateTime paymentDate;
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
        if (memberId <= 0) {
            throw new InvalidInputException("Member ID must be greater than 0.");
        }
        if (memberName == null || memberName.isBlank()) {
            throw new InvalidInputException("Member name is required.");
        }
        if (itemDescription == null || itemDescription.isBlank()) {
            throw new InvalidInputException("Activity or subscription is required.");
        }
        if (!Double.isFinite(originalAmount) || originalAmount <= 0) {
            throw new InvalidInputException("Amount must be greater than zero.");
        }
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent >= 100) {
            throw new InvalidInputException("Discount must be at least 0% and less than 100%.");
        }

        this.paymentId = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        this.memberId = memberId;
        this.memberName = memberName.trim();
        this.itemDescription = itemDescription.trim();
        this.originalAmount = originalAmount;
        this.discountPercent = discountPercent;
        this.finalAmount = originalAmount * (1.0 - discountPercent / 100.0);
        this.paymentDate = LocalDateTime.now();
    }

    @Override
    public double getFinalAmount() {
        return finalAmount;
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
        return """
               ========== SPORTS CLUB RECEIPT ==========
               Receipt / Payment ID: """ + paymentId + "\n"
                + "Date: " + paymentDate.format(RECEIPT_DATE_FORMAT) + "\n"
                + "Member ID: #" + memberId + "\n"
                + "Member: " + memberName + "\n"
                + "For: " + itemDescription + "\n"
                + String.format(Locale.US, "Original amount: %.2f EGP%n", originalAmount)
                + String.format(Locale.US, "Discount (%.2f%%): -%.2f EGP%n",
                        discountPercent, originalAmount - finalAmount)
                + String.format(Locale.US, "FINAL AMOUNT: %.2f EGP%n", finalAmount)
                + "Payment method: " + getPaymentMethod() + "\n"
                + "Status: " + status + "\n"
                + "=========================================\n"
                + "Thank you for choosing our sports club!";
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
                + " | " + String.format(Locale.US, "%.2f EGP", finalAmount)
                + " | " + getPaymentMethod() + " (" + status + ")";
    }
}