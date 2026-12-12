package com.sportsclub.service;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.DuplicateIdException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;
import com.sportsclub.exceptions.ScheduleConflictException;
import com.sportsclub.model.CardPayment;
import com.sportsclub.model.CashPayment;
import com.sportsclub.model.Coach;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.IndividualSport;
import com.sportsclub.model.Member;
import com.sportsclub.model.RegularMember;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VIPMember;

/**
 * Utility class that populates a {@link ClubManager} instance with realistic
 * sample activities, members, coaches, enrollments, schedules, and payments.
 */
public final class DataSeeder {

    private DataSeeder() {
        // Utility class; prevent instantiation.
    }

    /**
     * Populates the provided {@link ClubManager} with an initial set of
     * conflict-free sample data covering all concrete model subclasses.
     *
     * @param manager the club manager instance to seed
     * @throws IllegalArgumentException if {@code manager} is {@code null}
     * @throws IllegalStateException    if any built-in seed record violates domain rules
     */
    public static void seed(ClubManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("ClubManager cannot be null.");
        }

        try {
            // 1. Sports Activities (TeamSport, IndividualSport, FitnessClass)
            SportsActivity football = new TeamSport(101, "Football", 400.0, 20, 11, "Main Grass Pitch");
            SportsActivity basketball = new TeamSport(102, "Basketball", 350.0, 15, 5, "Indoor Court A");
            SportsActivity tennis = new IndividualSport(103, "Tennis", 500.0, 8, true, 120.0);
            SportsActivity swimming = new IndividualSport(104, "Swimming", 450.0, 12, false, 0.0);
            SportsActivity crossfit = new FitnessClass(105, "CrossFit HIIT", 300.0, 10, "High", 4);
            SportsActivity yoga = new FitnessClass(106, "Yoga & Mobility", 250.0, 14, "Low", 3);

            manager.addActivity(football);
            manager.addActivity(basketball);
            manager.addActivity(tennis);
            manager.addActivity(swimming);
            manager.addActivity(crossfit);
            manager.addActivity(yoga);

            // 2. Members (RegularMember & VIPMember)
            Member m1 = new RegularMember(1, "Ahmed Hassan", "ahmed.hassan@example.com", "01012345678");
            Member m2 = new VIPMember(2, "Sara Mahmoud", "sara.mahmoud@example.com", "01123456789", 0.20, true);
            Member m3 = new RegularMember(3, "Omar Khaled", "omar.khaled@example.com", "01234567890");
            Member m4 = new VIPMember(4, "Nour El-Din", "nour.eldin@example.com", "01545678901", 0.30, true);
            Member m5 = new VIPMember(5, "Mariam Tarek", "mariam.tarek@example.com", "01098765432", 0.15, false);

            manager.addMember(m1);
            manager.addMember(m2);
            manager.addMember(m3);
            manager.addMember(m4);
            manager.addMember(m5);

            // 3. Coaches
            manager.addCoach(new Coach(201, "Youssef Adel", "youssef.adel@sportsclub.com",
                    "01011112222", "Football", 12000.0, 8));
            manager.addCoach(new Coach(202, "Salma Nabil", "salma.nabil@sportsclub.com",
                    "01122223333", "Tennis & Swimming", 10500.0, 6));
            manager.addCoach(new Coach(203, "Karim Fathy", "karim.fathy@sportsclub.com",
                    "01233334444", "Fitness & CrossFit", 9500.0, 5));
            manager.addCoach(new Coach(204, "Hany Mansour", "hany.mansour@sportsclub.com",
                    "01544445555", "Basketball & Yoga", 11000.0, 7));

            // 4. Member-Activity Enrollments
            manager.enrollMemberInActivity(1, 101);
            manager.enrollMemberInActivity(1, 105);
            manager.enrollMemberInActivity(2, 103);
            manager.enrollMemberInActivity(2, 106);
            manager.enrollMemberInActivity(3, 102);
            manager.enrollMemberInActivity(3, 104);
            manager.enrollMemberInActivity(4, 101);
            manager.enrollMemberInActivity(4, 104);
            manager.enrollMemberInActivity(4, 105);
            manager.enrollMemberInActivity(5, 103);

            // 5. Training Schedules (verified conflict-free by day, location, and coach)
            manager.addSchedule(new Schedule(301, 101, 201, "Saturday", "16:00", "18:00", "Main Grass Pitch"));
            manager.addSchedule(new Schedule(302, 102, 204, "Sunday", "17:00", "19:00", "Indoor Court A"));
            manager.addSchedule(new Schedule(303, 103, 202, "Monday", "15:00", "16:30", "Tennis Court 1"));
            manager.addSchedule(new Schedule(304, 104, 202, "Monday", "17:00", "18:30", "Olympic Pool"));
            manager.addSchedule(new Schedule(305, 105, 203, "Tuesday", "18:00", "19:30", "Studio B"));
            manager.addSchedule(new Schedule(306, 106, 204, "Wednesday", "19:00", "20:00", "Studio A"));

            // 6. Payments (dynamically applying each member's discount rate to the activity's monthly fee)
            manager.recordPayment(new CashPayment(
                    m1.getId(), m1.getName(), football.getName() + " Monthly Subscription",
                    football.calculateMonthlyFee(), m1.getDiscountRate() * 100.0, 600.0));

            manager.recordPayment(new CardPayment(
                    m2.getId(), m2.getName(), tennis.getName() + " Monthly Subscription",
                    tennis.calculateMonthlyFee(), m2.getDiscountRate() * 100.0,
                    m2.getName(), "4111 2222 3333 4444", "321"));

            manager.recordPayment(new CashPayment(
                    m3.getId(), m3.getName(), swimming.getName() + " Monthly Subscription",
                    swimming.calculateMonthlyFee(), m3.getDiscountRate() * 100.0, 500.0));

            manager.recordPayment(new CardPayment(
                    m4.getId(), m4.getName(), crossfit.getName() + " Monthly Subscription",
                    crossfit.calculateMonthlyFee(), m4.getDiscountRate() * 100.0,
                    m4.getName(), "5500-1234-5678-9876", "845"));

        } catch (InvalidInputException | DuplicateIdException | EntityNotFoundException
                | ActivityFullException | ScheduleConflictException | PaymentFailedException ex) {
            throw new IllegalStateException("Failed to seed initial club data: " + ex.getMessage(), ex);
        }
    }
}