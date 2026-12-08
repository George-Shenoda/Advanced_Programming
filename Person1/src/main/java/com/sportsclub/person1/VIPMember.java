/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.person1;

/**
 *
 * @author anton
 */
public class VIPMember extends Member {
    private double discountRate;
    private boolean lockerIncluded;

    
    public void setDiscountRate(double discountRate) throws InvalidInputException {
        if (Double.isNaN(discountRate) || discountRate < 0.05 || discountRate > 0.50) {
            throw new InvalidInputException("VIP discount rate must be between 0.05 and 0.50.");
        }
        this.discountRate = discountRate;
    }
    
    
    public VIPMember(int id, String name, String email, String phone,
                     double discountRate, boolean lockerIncluded) throws InvalidInputException {
        super(id, name, email, phone);
        setDiscountRate(discountRate);
        this.lockerIncluded = lockerIncluded;
    }

    

    public void setLockerIncluded(boolean lockerIncluded) {
        this.lockerIncluded = lockerIncluded;
    }
    
    public boolean isLockerIncluded() {
        return lockerIncluded;
    }

    @Override
    public double getDiscountRate() {
        return discountRate;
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
