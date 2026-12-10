package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

/**
 * Represents a team-based sports activity with a fixed team size and playing field type.
 */
public class TeamSport extends SportsActivity {

    private int teamSize;
    private String fieldType;

    /**
     * Constructs a new {@code TeamSport} after validating all fields.
     *
     * @param id          unique positive activity identifier
     * @param name        activity name
     * @param baseFee     base monthly fee in EGP
     * @param maxCapacity maximum number of enrolled members
     * @param teamSize    number of players per team (must be greater than 0)
     * @param fieldType   field or court type (must not be blank)
     * @throws InvalidInputException if any field fails validation
     */
    public TeamSport(int id, String name, double baseFee, int maxCapacity,
                     int teamSize, String fieldType) throws InvalidInputException {
        super(id, name, baseFee, maxCapacity);
        setTeamSize(teamSize);
        setFieldType(fieldType);
    }

    @Override
    public double calculateMonthlyFee() {
        return getBaseFee() + (teamSize * 10.0);
    }

    @Override
    public String getActivityType() {
        return "Team Sport";
    }

    @Override
    public String getDetails() {
        return "Team Size: " + teamSize + ", Field: " + fieldType;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public final void setTeamSize(int teamSize) throws InvalidInputException {
        if (teamSize <= 0) {
            throw new InvalidInputException("Team size must be greater than 0.");
        }
        this.teamSize = teamSize;
    }

    public String getFieldType() {
        return fieldType;
    }

    public final void setFieldType(String fieldType) throws InvalidInputException {
        if (fieldType == null || fieldType.trim().isEmpty()) {
            throw new InvalidInputException("Field type cannot be empty.");
        }
        this.fieldType = fieldType.trim();
    }
}