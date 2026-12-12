package com.sportsclub.model;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SportsActivity} subclasses ({@link TeamSport},
 * {@link IndividualSport}, {@link FitnessClass}) and {@link Schedule}.
 */
class ActivityAndScheduleTest {

    @Test
    void activitySubclasses_calculateFeesAndBookingCapacity() throws Exception {
        TeamSport football = new TeamSport(101, "Football", 400.0, 2, 11, "Main Pitch");
        IndividualSport tennis = new IndividualSport(102, "Tennis", 500.0, 5, true, 120.0);
        IndividualSport swimming = new IndividualSport(103, "Swimming", 450.0, 5, false, 120.0);
        FitnessClass yoga = new FitnessClass(104, "Yoga", 250.0, 5, "Low", 3);

        // 400 + (11 * 10) = 510
        assertEquals(510.0, football.calculateMonthlyFee(), 0.001);
        assertEquals("Team Sport", football.getActivityType());

        // 500 + 120 = 620 when equipment required; 450 when not required
        assertEquals(620.0, tennis.calculateMonthlyFee(), 0.001);
        assertEquals(450.0, swimming.calculateMonthlyFee(), 0.001);

        // 250 + (3 * 25) = 325
        assertEquals(325.0, yoga.calculateMonthlyFee(), 0.001);
        assertEquals("Fitness Class", yoga.getActivityType());

        football.bookSpot(1);
        football.bookSpot(1); // Idempotent duplicate booking should not consume an extra spot
        assertEquals(1, football.getEnrolledCount());
        assertEquals(1, football.getAvailableSpots());
        assertTrue(football.isBookedBy(1));

        football.bookSpot(2);
        assertEquals(0, football.getAvailableSpots());

        ActivityFullException fullEx = assertThrows(
                ActivityFullException.class, () -> football.bookSpot(3));
        assertTrue(fullEx.getMessage().toLowerCase().contains("full"));

        // Cannot shrink maxCapacity below current enrolled count (2)
        assertThrows(InvalidInputException.class, () -> football.setMaxCapacity(1));

        football.cancelBooking(1);
        assertEquals(1, football.getAvailableSpots());
        assertFalse(football.isBookedBy(1));

        assertThrows(EntityNotFoundException.class, () -> football.cancelBooking(99));
    }

    @Test
    void activity_invalidInputs_throwInvalidInputException() {
        assertThrows(InvalidInputException.class, () ->
                new TeamSport(0, "Football", 400.0, 10, 11, "Pitch"));
        assertThrows(InvalidInputException.class, () ->
                new TeamSport(1, " ", 400.0, 10, 11, "Pitch"));
        assertThrows(InvalidInputException.class, () ->
                new TeamSport(1, "Football", -10.0, 10, 11, "Pitch"));
        assertThrows(InvalidInputException.class, () ->
                new TeamSport(1, "Football", 400.0, 0, 11, "Pitch"));
        assertThrows(InvalidInputException.class, () ->
                new TeamSport(1, "Football", 400.0, 10, 0, "Pitch"));
        assertThrows(InvalidInputException.class, () ->
                new TeamSport(1, "Football", 400.0, 10, 11, ""));
        assertThrows(InvalidInputException.class, () ->
                new IndividualSport(2, "Tennis", 400.0, 10, true, -5.0));
        assertThrows(InvalidInputException.class, () ->
                new FitnessClass(3, "HIIT", 300.0, 10, "", 3));
        assertThrows(InvalidInputException.class, () ->
                new FitnessClass(3, "HIIT", 300.0, 10, "High", 0));
    }

    @Test
    void schedule_conflictDetectionAndTimeValidation() throws Exception {
        Schedule s1 = new Schedule(1, 101, 201, "Monday", "14:00", "16:00", "Court A");
        Schedule s2OverlapCourt = new Schedule(2, 102, 202, "Monday", "15:00", "17:00", "Court A");
        Schedule s3OverlapCoach = new Schedule(3, 102, 201, "Monday", "15:30", "16:30", "Court B");
        Schedule s4BackToBack = new Schedule(4, 102, 201, "Monday", "16:00", "18:00", "Court A");
        Schedule s5DifferentDay = new Schedule(5, 101, 201, "Tuesday", "14:00", "16:00", "Court A");

        assertEquals("Monday", s1.getDayOfWeek());
        assertEquals("14:00", s1.getStartTime());
        assertEquals("16:00", s1.getEndTime());
        assertEquals("14:00 - 16:00", s1.getTimeSlot());

        assertTrue(s1.conflictsWith(s2OverlapCourt));
        assertTrue(s1.conflictsWith(s3OverlapCoach));
        assertFalse(s1.conflictsWith(s4BackToBack));
        assertFalse(s1.conflictsWith(s5DifferentDay));

        // End time must be strictly after start time
        assertThrows(InvalidInputException.class, () ->
                new Schedule(6, 101, 201, "Monday", "16:00", "16:00", "Court A"));
        assertThrows(InvalidInputException.class, () ->
                new Schedule(7, 101, 201, "Monday", "17:00", "15:00", "Court A"));
        assertThrows(InvalidInputException.class, () ->
                new Schedule(8, 101, 201, "Funday", "10:00", "11:00", "Court A"));
        assertThrows(InvalidInputException.class, () ->
                new Schedule(9, 101, 201, "Monday", "25:00", "26:00", "Court A"));
    }
}