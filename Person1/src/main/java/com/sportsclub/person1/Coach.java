/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.person1;

/**
 *
 * @author anton
 */
public class Coach extends Person1 {
    private String specialization;
    private double salary;
    private int yearsOfExperience;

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

    public void setSpecialization(String specialization) throws InvalidInputException {
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new InvalidInputException("Specialization cannot be empty.");
        }
        this.specialization = specialization.trim();
    }

    public void setSalary(double salary) throws InvalidInputException {
        if (Double.isNaN(salary) || salary < 0) {
            throw new InvalidInputException("Salary cannot be negative.");
        }
        this.salary = salary;
    }

    public void setYearsOfExperience(int years) throws InvalidInputException {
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
        return "[Coach] #" + getId() + " " + getName() + " | " + specialization
                + " | " + yearsOfExperience + " yrs | salary " + salary;
    }
}
