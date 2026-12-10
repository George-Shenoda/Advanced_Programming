package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

/**
 * Represents a standard club member with no membership discount.
 */
public class RegularMember extends Member {

    /**
     * Constructs a new {@code RegularMember} after validating base person fields.
     *
     * @param id    unique positive identifier
     * @param name  member's full name
     * @param email member's email address
     * @param phone member's phone number
     * @throws InvalidInputException if any base field fails validation
     */
    public RegularMember(int id, String name, String email, String phone) throws InvalidInputException {
        super(id, name, email, phone);
    }

    @Override
    public double getDiscountRate() {
        return 0.0;
    }

    @Override
    public String getMembershipTier() {
        return "Regular";
    }
}