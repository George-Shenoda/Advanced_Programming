package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import java.util.ArrayList;

/**
 * Abstract base class representing a club member who can register in sports activities.
 */
public abstract class Member extends Person {

    private final ArrayList<Integer> registeredActivityIds = new ArrayList<>();

    /**
     * Constructs a new {@code Member} after validating base person fields.
     *
     * @param id    unique positive identifier
     * @param name  member's full name
     * @param email member's email address
     * @param phone member's phone number
     * @throws InvalidInputException if any base field fails validation
     */
    public Member(int id, String name, String email, String phone) throws InvalidInputException {
        super(id, name, email, phone);
    }

    /**
     * Returns the membership discount rate as a decimal (e.g., {@code 0.0} for 0%, {@code 0.20} for 20%).
     *
     * @return discount rate between {@code 0.0} and {@code 1.0}
     */
    public abstract double getDiscountRate();

    /**
     * Returns the membership tier label (e.g., {@code "Regular"} or {@code "VIP"}).
     *
     * @return membership tier name
     */
    public abstract String getMembershipTier();

    /**
     * Registers an activity ID for this member; ignores non-positive or duplicate IDs.
     *
     * @param activityId positive identifier of the activity
     */
    public void addActivityId(int activityId) {
        if (activityId > 0 && !registeredActivityIds.contains(activityId)) {
            registeredActivityIds.add(activityId);
        }
    }

    /**
     * Removes a registered activity ID from this member if present.
     *
     * @param activityId identifier of the activity to remove
     */
    public void removeActivityId(int activityId) {
        registeredActivityIds.remove(Integer.valueOf(activityId));
    }

    /**
     * Returns a defensive copy of the registered activity IDs so callers
     * cannot modify the internal list directly.
     *
     * @return a new {@link ArrayList} containing the member's registered activity IDs
     */
    public ArrayList<Integer> getRegisteredActivityIds() {
        return new ArrayList<>(registeredActivityIds);
    }

    /**
     * Returns the total count of registered activities (used by JavaFX {@code TableView}).
     *
     * @return number of registered activities
     */
    public int getActivitiesCount() {
        return registeredActivityIds.size();
    }

    /**
     * Returns the discount rate formatted as a percentage string (e.g., {@code "20%"}).
     *
     * @return formatted discount string
     */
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
                + " | " + getEmail()
                + " | discount " + getDiscountDisplay()
                + " | activities: " + getActivitiesCount();
    }
}