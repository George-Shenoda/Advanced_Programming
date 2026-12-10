/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sportsclub.model;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.interfaces.Bookable;
import java.util.ArrayList;

public abstract class SportsActivity implements Comparable<SportsActivity>, Bookable {

    private int activityId;
    private String name;
    private double baseFee;
    private int maxCapacity;
    private ArrayList<Integer> enrolledMemberIds;

    public SportsActivity(int activityId, String name, double baseFee, int maxCapacity) throws InvalidInputException {
        // بننادي الـ setters عشان تتحقق من صحة البيانات قبل ما تخزنها
        setActivityId(activityId);
        setName(name);
        setBaseFee(baseFee);
        setMaxCapacity(maxCapacity);
        this.enrolledMemberIds = new ArrayList<>();
    }

    // --- الدوال المجردة (لازم تتكتب في الكلاسات اللي بتورث) ---
    public abstract double calculateMonthlyFee();

    public abstract String getActivityType();

    public abstract String getDetails();

    // --- الترتيب (Comparable) ---
    @Override
    public int compareTo(SportsActivity other) {
        double myFee = this.calculateMonthlyFee();
        double otherFee = other.calculateMonthlyFee();

        if (myFee < otherFee) {
            return -1;
        } else if (myFee > otherFee) {
            return 1;
        } else {
            // لو السعر متساوي، نرتب أبجدياً حسب الاسم
            return this.name.compareToIgnoreCase(other.name);
        }
    }

    // --- دوال الحجز (Bookable) ---
    @Override
    public void bookSpot(int memberId) throws ActivityFullException {
        if (enrolledMemberIds.size() >= maxCapacity) {
            throw new ActivityFullException("Activity is full! Max capacity reached.");
        }
        if (isBookedBy(memberId)) {
            return; // العضو مسجل بالفعل
        }
        enrolledMemberIds.add(memberId);
    }

    @Override
    public void cancelBooking(int memberId) throws EntityNotFoundException {
        if (!isBookedBy(memberId)) {
            throw new EntityNotFoundException("Member ID " + memberId + " is not booked in this activity.");
        }
        // بنستخدم Integer.valueOf عشان يمسح الرقم نفسه مش الـ index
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

    // --- Getters & TableView Helpers ---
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

    public ArrayList<Integer> getEnrolledMemberIds() {
        return enrolledMemberIds;
    }

    // --- Setters مع التحقق من المدخلات (Validation) ---
    public void setActivityId(int activityId) throws InvalidInputException {
        if (activityId <= 0) {
            throw new InvalidInputException("Activity ID must be greater than 0.");
        }
        this.activityId = activityId;
    }

    public void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Activity name cannot be empty.");
        }
        this.name = name;
    }

    public void setBaseFee(double baseFee) throws InvalidInputException {
        if (baseFee < 0) {
            throw new InvalidInputException("Base fee cannot be negative.");
        }
        this.baseFee = baseFee;
    }

    public void setMaxCapacity(int maxCapacity) throws InvalidInputException {
        if (maxCapacity <= 0) {
            throw new InvalidInputException("Max capacity must be greater than 0.");
        }
        this.maxCapacity = maxCapacity;
    }
}
