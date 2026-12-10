package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import java.util.Locale;

/**
 * Represents an individual sports activity that may require specialized equipment
 * for an additional monthly fee.
 */
public class IndividualSport extends SportsActivity {

    private boolean requiresEquipment;
    private double equipmentFee;

    /**
     * Constructs a new {@code IndividualSport} after validating all fields.
     *
     * @param id                unique positive activity identifier
     * @param name              activity name
     * @param baseFee           base monthly fee in EGP
     * @param maxCapacity       maximum number of enrolled members
     * @param requiresEquipment {@code true} if club equipment is required
     * @param equipmentFee      additional equipment fee in EGP (must be finite and non-negative)
     * @throws InvalidInputException if any field fails validation
     */
    public IndividualSport(int id, String name, double baseFee, int maxCapacity,
                           boolean requiresEquipment, double equipmentFee) throws InvalidInputException {
        super(id, name, baseFee, maxCapacity);
        setRequiresEquipment(requiresEquipment);
        setEquipmentFee(equipmentFee);
    }

    @Override
    public double calculateMonthlyFee() {
        return requiresEquipment ? (getBaseFee() + equipmentFee) : getBaseFee();
    }

    @Override
    public String getActivityType() {
        return "Individual Sport";
    }

    @Override
    public String getDetails() {
        return "Requires Equipment: " + (requiresEquipment ? "Yes" : "No")
                + ", Equipment Fee: " + String.format(Locale.US, "%.2f EGP", equipmentFee);
    }

    public boolean isRequiresEquipment() {
        return requiresEquipment;
    }

    public final void setRequiresEquipment(boolean requiresEquipment) {
        this.requiresEquipment = requiresEquipment;
    }

    public double getEquipmentFee() {
        return equipmentFee;
    }

    public final void setEquipmentFee(double equipmentFee) throws InvalidInputException {
        if (!Double.isFinite(equipmentFee) || equipmentFee < 0) {
            throw new InvalidInputException("Equipment fee must be a valid non-negative number.");
        }
        this.equipmentFee = equipmentFee;
    }
}