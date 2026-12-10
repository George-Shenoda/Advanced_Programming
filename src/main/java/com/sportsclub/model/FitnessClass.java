/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

public class FitnessClass extends SportsActivity {

    private String intensityLevel;
    private int sessionsPerWeek;

    public FitnessClass(int id, String name, double baseFee, int maxCapacity, String intensityLevel, int sessionsPerWeek) throws InvalidInputException {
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

    public void setIntensityLevel(String intensityLevel) throws InvalidInputException {
        if (intensityLevel == null || intensityLevel.trim().isEmpty()) {
            throw new InvalidInputException("Intensity level cannot be empty.");
        }
        this.intensityLevel = intensityLevel;
    }

    public int getSessionsPerWeek() {
        return sessionsPerWeek;
    }

    public void setSessionsPerWeek(int sessionsPerWeek) throws InvalidInputException {
        if (sessionsPerWeek <= 0) {
            throw new InvalidInputException("Sessions per week must be greater than 0.");
        }
        this.sessionsPerWeek = sessionsPerWeek;
    }
}
