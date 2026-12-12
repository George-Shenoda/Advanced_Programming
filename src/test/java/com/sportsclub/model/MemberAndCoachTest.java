package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Person}, {@link RegularMember}, {@link VIPMember}, and {@link Coach}
 * covering validation rules, discounts, activity tracking, and salary/experience checks.
 */
class MemberAndCoachTest {

    @Test
    void regularAndVipMembers_discountsAndActivities() throws Exception {
        RegularMember regular = new RegularMember(1, "Ali Hassan", "ali@example.com", "01012345678");
        assertEquals(0.0, regular.getDiscountRate(), 0.001);
        assertEquals("Regular", regular.getMembershipTier());

        regular.addActivityId(101);
        regular.addActivityId(101); // Duplicate ID ignored
        regular.addActivityId(102);
        assertEquals(2, regular.getActivitiesCount());
        assertTrue(regular.getRegisteredActivityIds().contains(101));

        regular.removeActivityId(101);
        assertEquals(1, regular.getActivitiesCount());
        assertFalse(regular.getRegisteredActivityIds().contains(101));

        VIPMember vip = new VIPMember(2, "Sara Ali", "sara@example.com", "01198765432", 0.25, true);
        assertEquals(0.25, vip.getDiscountRate(), 0.001);
        assertTrue(vip.isLockerIncluded());
        assertEquals("VIP", vip.getMembershipTier());
    }

    @Test
    void coach_validAndInvalidFields() throws Exception {
        Coach coach = new Coach(
                201, "Youssef Adel", "youssef@club.com", "01055556666", "Tennis", 12000.0, 5);

        assertEquals(201, coach.getId());
        assertEquals("Youssef Adel", coach.getName());
        assertEquals("Tennis", coach.getSpecialization());
        assertEquals(12000.0, coach.getSalary(), 0.001);
        assertEquals(5, coach.getYearsOfExperience());

        assertThrows(InvalidInputException.class, () ->
                new RegularMember(0, "Ali", "ali@example.com", "01012345678"));
        assertThrows(InvalidInputException.class, () ->
                new RegularMember(1, "", "ali@example.com", "01012345678"));
        assertThrows(InvalidInputException.class, () ->
                new RegularMember(1, "Ali", "not-an-email", "01012345678"));
        assertThrows(InvalidInputException.class, () ->
                new RegularMember(1, "Ali", "ali@example.com", "  "));
        assertThrows(InvalidInputException.class, () ->
                new VIPMember(2, "Sara", "sara@example.com", "01198765432", 1.5, true));
        assertThrows(InvalidInputException.class, () ->
                new Coach(202, "Coach", "c@club.com", "01055556666", "", 8000.0, 2));
        assertThrows(InvalidInputException.class, () ->
                new Coach(202, "Coach", "c@club.com", "01055556666", "Yoga", -100.0, 2));
        assertThrows(InvalidInputException.class, () ->
                new Coach(202, "Coach", "c@club.com", "01055556666", "Yoga", 8000.0, -1));
    }
}