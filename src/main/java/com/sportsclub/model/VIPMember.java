package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

/**
 * Represents a VIP club member with a configurable discount rate (5%–50%)
 * and an optional personal locker privilege.
 */
public class VIPMember extends Member {

    private double discountRate;
    private boolean lockerIncluded;

    /**
     * Constructs a new {@code VIPMember} after validating all fields.
     *
     * @param id             unique positive identifier
     * @param name           member's full name
     * @param email          member's email address
     * @param phone          member's phone number
     * @param discountRate   discount rate between {@code 0.05} (5%) and {@code 0.50} (50%)
     * @param lockerIncluded {@code true} if a personal locker is included
     * @throws InvalidInputException if any field fails validation
     */
    public VIPMember(int id, String name, String email, String phone,
                     double discountRate, boolean lockerIncluded) throws InvalidInputException {
        super(id, name, email, phone);
        setDiscountRate(discountRate);
        this.lockerIncluded = lockerIncluded;
    }

    @Override
    public double getDiscountRate() {
        return discountRate;
    }

    /**
     * Sets the VIP discount rate.
     *
     * @param discountRate decimal rate between {@code 0.05} and {@code 0.50} inclusive
     * @throws InvalidInputException if the rate is not finite or outside {@code [0.05, 0.50]}
     */
    public final void setDiscountRate(double discountRate) throws InvalidInputException {
        if (!Double.isFinite(discountRate) || discountRate < 0.05 || discountRate > 0.50) {
            throw new InvalidInputException("VIP discount rate must be between 0.05 and 0.50.");
        }
        this.discountRate = discountRate;
    }

    public boolean isLockerIncluded() {
        return lockerIncluded;
    }

    public void setLockerIncluded(boolean lockerIncluded) {
        this.lockerIncluded = lockerIncluded;
    }

    @Override
    public String getMembershipTier() {
        return "VIP";
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | locker: " + (lockerIncluded ? "yes" : "no");
    }
}