package com.sportsclub.model;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.interfaces.Bookable;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Abstract base class representing a bookable sports activity in the club
 * (such as a {@link TeamSport}, {@link IndividualSport}, or {@link FitnessClass}).
 */
public abstract class SportsActivity implements Comparable<SportsActivity>, Bookable {

    private int activityId;
    private String name;
    private double baseFee;
    private int maxCapacity;
    private final ArrayList<Integer> enrolledMemberIds = new ArrayList<>();

    /**
     * Constructs a new {@code SportsActivity} after validating all base fields.
     *
     * @param activityId  unique positive identifier
     * @param name        activity display name (must not be blank)
     * @param baseFee     base monthly fee in EGP (must be finite and non-negative)
     * @param maxCapacity maximum number of enrolled members (must be greater than 0)
     * @throws InvalidInputException if any field fails validation
     */
    public SportsActivity(int activityId, String name, double baseFee, int maxCapacity)
            throws InvalidInputException {
        setActivityId(activityId);
        setName(name);
        setBaseFee(baseFee);
        setMaxCapacity(maxCapacity);
    }

    /**
     * Calculates the total monthly fee for this activity in EGP.
     *
     * @return calculated monthly fee
     */
    public abstract double calculateMonthlyFee();

    /**
     * Returns the category label of this activity (e.g., "Team Sport").
     *
     * @return activity type label
     */
    public abstract String getActivityType();

    /**
     * Returns a formatted summary of subtype-specific details.
     *
     * @return activity details string
     */
    public abstract String getDetails();

    @Override
    public int compareTo(SportsActivity other) {
        if (other == null) {
            return 1;
        }
        int feeCompare = Double.compare(this.calculateMonthlyFee(), other.calculateMonthlyFee());
        if (feeCompare != 0) {
            return feeCompare;
        }
        int nameCompare = this.name.compareToIgnoreCase(other.name);
        return (nameCompare != 0) ? nameCompare : Integer.compare(this.activityId, other.activityId);
    }

    @Override
    public void bookSpot(int memberId) throws ActivityFullException {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Member ID must be greater than 0.");
        }
        if (isBookedBy(memberId)) {
            return;
        }
        if (enrolledMemberIds.size() >= maxCapacity) {
            throw new ActivityFullException("Activity is full! Max capacity reached.");
        }
        enrolledMemberIds.add(memberId);
    }

    @Override
    public void cancelBooking(int memberId) throws EntityNotFoundException {
        if (!isBookedBy(memberId)) {
            throw new EntityNotFoundException("Member ID " + memberId + " is not booked in this activity.");
        }
        enrolledMemberIds.remove(Integer.valueOf(memberId));
    }

    @Override
    public int getAvailableSpots() {
        return maxCapacity - enrolledMemberIds.size();
    }

    @Override
    public boolean isBookedBy(int memberId) {
        return enrolledMemberIds.contains(memberId);
    }

    public int getActivityId() {
        return activityId;
    }

    public String getName() {
        return name;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getEnrolledCount() {
        return enrolledMemberIds.size();
    }

    public double getMonthlyFee() {
        return calculateMonthlyFee();
    }

    /**
     * Returns a defensive copy of the enrolled member IDs so callers
     * cannot bypass capacity validation.
     *
     * @return a new {@link ArrayList} containing enrolled member IDs
     */
    public ArrayList<Integer> getEnrolledMemberIds() {
        return new ArrayList<>(enrolledMemberIds);
    }

    public final void setActivityId(int activityId) throws InvalidInputException {
        if (activityId <= 0) {
            throw new InvalidInputException("Activity ID must be greater than 0.");
        }
        this.activityId = activityId;
    }

    public final void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Activity name cannot be empty.");
        }
        this.name = name.trim();
    }

    public final void setBaseFee(double baseFee) throws InvalidInputException {
        if (!Double.isFinite(baseFee) || baseFee < 0) {
            throw new InvalidInputException("Base fee must be a valid non-negative number.");
        }
        this.baseFee = baseFee;
    }

    public final void setMaxCapacity(int maxCapacity) throws InvalidInputException {
        if (maxCapacity <= 0) {
            throw new InvalidInputException("Max capacity must be greater than 0.");
        }
        if (maxCapacity < enrolledMemberIds.size()) {
            throw new InvalidInputException(
                    "Max capacity cannot be less than currently enrolled members (" + enrolledMemberIds.size() + ").");
        }
        this.maxCapacity = maxCapacity;
    }

    @Override
    public String toString() {
        return "#" + activityId + " " + name + " (" + getActivityType() + ") - "
                + String.format(Locale.US, "%.2f EGP/mo", calculateMonthlyFee());
    }
}