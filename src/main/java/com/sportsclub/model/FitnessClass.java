package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

/**
 * Represents a scheduled group fitness class defined by intensity level
 * and weekly session frequency.
 */
public class FitnessClass extends SportsActivity {

    private String intensityLevel;
    private int sessionsPerWeek;

    /**
     * Constructs a new {@code FitnessClass} after validating all fields.
     *
     * @param id              unique positive activity identifier
     * @param name            class name
     * @param baseFee         base monthly fee in EGP
     * @param maxCapacity     maximum number of enrolled members
     * @param intensityLevel  intensity classification (e.g., Low, Medium, High; must not be blank)
     * @param sessionsPerWeek number of sessions held per week (must be greater than 0)
     * @throws InvalidInputException if any field fails validation
     */
    public FitnessClass(int id, String name, double baseFee, int maxCapacity,
                        String intensityLevel, int sessionsPerWeek) throws InvalidInputException {
        super(id, name, baseFee, maxCapacity);
        setIntensityLevel(intensityLevel);
        setSessionsPerWeek(sessionsPerWeek);
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseFee() + (sessionsPerWeek * 25.0);
    }

    @Override
    public String getActivityType() {
        return "Fitness Class";
    }

    @Override
    public String getDetails() {
        return "Intensity: " + intensityLevel + ", Sessions/Week: " + sessionsPerWeek;
    }

    public String getIntensityLevel() {
        return intensityLevel;
    }

    public final void setIntensityLevel(String intensityLevel) throws InvalidInputException {
        if (intensityLevel == null || intensityLevel.trim().isEmpty()) {
            throw new InvalidInputException("Intensity level cannot be empty.");
        }
        this.intensityLevel = intensityLevel.trim();
    }

    public int getSessionsPerWeek() {
        return sessionsPerWeek;
    }

    public final void setSessionsPerWeek(int sessionsPerWeek) throws InvalidInputException {
        if (sessionsPerWeek <= 0) {
            throw new InvalidInputException("Sessions per week must be greater than 0.");
        }
        this.sessionsPerWeek = sessionsPerWeek;
    }
}