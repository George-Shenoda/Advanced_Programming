/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.person1;

/**
 *
 * @author anton
 */
public class RegularMember extends Member {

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
