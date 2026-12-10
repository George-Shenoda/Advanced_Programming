/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

public class IndividualSport extends SportsActivity {

    private boolean requiresEquipment;
    private double equipmentFee;

    public IndividualSport(int id, String name, double baseFee, int maxCapacity, boolean requiresEquipment, double equipmentFee) throws InvalidInputException {
        super(id, name, baseFee, maxCapacity);
        setRequiresEquipment(requiresEquipment);
        setEquipmentFee(equipmentFee);
    }

    @Override
    public double calculateMonthlyFee() {
        if (requiresEquipment) {
            return getBaseFee() + equipmentFee;
        } else {
            return getBaseFee();
        }
    }

    @Override
    public String getActivityType() {
        return "Individual Sport";
    }

    @Override
    public String getDetails() {
        return "Requires Equipment: " + requiresEquipment + ", Equipment Fee: " + equipmentFee;
    }

    public boolean isRequiresEquipment() {
        return requiresEquipment;
    }

    public void setRequiresEquipment(boolean requiresEquipment) {
        this.requiresEquipment = requiresEquipment;
    }

    public double getEquipmentFee() {
        return equipmentFee;
    }

    public void setEquipmentFee(double equipmentFee) throws InvalidInputException {
        if (equipmentFee < 0) {
            throw new InvalidInputException("Equipment fee cannot be negative.");
        }
        this.equipmentFee = equipmentFee;
    }
}
