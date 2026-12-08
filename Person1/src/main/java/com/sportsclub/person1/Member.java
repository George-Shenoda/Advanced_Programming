/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.person1;

/**
 *
 * @author anton
 */
import java.util.ArrayList;

/** A club member who can register in sports activities. */
public abstract class Member extends Person1 {
    private final ArrayList<Integer> registeredActivityIds = new ArrayList<>();

    public Member(int id, String name, String email, String phone) throws InvalidInputException {
        super(id, name, email, phone);
    }

    public abstract double getDiscountRate();
    public abstract String getMembershipTier();

    /** Adds an activity ID; ignores invalid or duplicate IDs. */
    public void addActivityId(int activityId) {
        if (activityId > 0 && !registeredActivityIds.contains(activityId)) {
            registeredActivityIds.add(activityId);
        }
    }

    public void removeActivityId(int activityId) {
        registeredActivityIds.remove(Integer.valueOf(activityId));
    }

    /** Returns a copy so callers cannot modify the internal list. */
    public ArrayList<Integer> getRegisteredActivityIds() {
        return new ArrayList<>(registeredActivityIds);
    }

    // TableView helpers
    public int getActivitiesCount() {
        return registeredActivityIds.size();
    }

    public String getDiscountDisplay() {
        return String.format("%.0f%%", getDiscountRate() * 100);
    }

    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public String getSummary() {
        return "[" + getMembershipTier() + "] #" + getId() + " " + getName()
                + " | " + getEmail() + " | discount " + getDiscountDisplay()
                + " | activities: " + getActivitiesCount();
    }
}
