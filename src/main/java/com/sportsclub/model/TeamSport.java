/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

public class TeamSport extends SportsActivity {

    private int teamSize;
    private String fieldType;

    public TeamSport(int id, String name, double baseFee, int maxCapacity, int teamSize, String fieldType) throws InvalidInputException {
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

    public void setTeamSize(int teamSize) throws InvalidInputException {
        if (teamSize <= 0) {
            throw new InvalidInputException("Team size must be greater than 0.");
        }
        this.teamSize = teamSize;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) throws InvalidInputException {
        if (fieldType == null || fieldType.trim().isEmpty()) {
            throw new InvalidInputException("Field type cannot be empty.");
        }
        this.fieldType = fieldType;
    }
}
