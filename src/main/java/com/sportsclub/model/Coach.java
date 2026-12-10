package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

/**
 * Represents a club coach with a sports specialization, salary,
 * and years of coaching experience.
 */
public class Coach extends Person {

    private String specialization;
    private double salary;
    private int yearsOfExperience;

    /**
     * Constructs a new {@code Coach} after validating all fields.
     *
     * @param id                unique positive identifier
     * @param name              coach's full name
     * @param email             coach's email address
     * @param phone             coach's phone number
     * @param specialization    primary sport or coaching specialty (must not be blank)
     * @param salary            coach's salary (must be a finite non-negative number)
     * @param yearsOfExperience years of coaching experience (must be non-negative)
     * @throws InvalidInputException if any field fails validation
     */
    public Coach(int id, String name, String email, String phone,
                 String specialization, double salary, int yearsOfExperience) throws InvalidInputException {
        super(id, name, email, phone);
        setSpecialization(specialization);
        setSalary(salary);
        setYearsOfExperience(yearsOfExperience);
    }

    public String getSpecialization() {
        return specialization;
    }

    public double getSalary() {
        return salary;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public final void setSpecialization(String specialization) throws InvalidInputException {
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new InvalidInputException("Specialization cannot be empty.");
        }
        this.specialization = specialization.trim();
    }

    public final void setSalary(double salary) throws InvalidInputException {
        if (!Double.isFinite(salary) || salary < 0) {
            throw new InvalidInputException("Salary must be a valid non-negative number.");
        }
        this.salary = salary;
    }

    public final void setYearsOfExperience(int years) throws InvalidInputException {
        if (years < 0) {
            throw new InvalidInputException("Years of experience cannot be negative.");
        }
        this.yearsOfExperience = years;
    }

    @Override
    public String getRole() {
        return "Coach";
    }

    @Override
    public String getSummary() {
        return "[Coach] #" + getId() + " " + getName()
                + " | " + specialization
                + " | " + yearsOfExperience + " yrs"
                + " | salary: " + String.format("%.2f", salary);
    }
}