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
import com.sportsclub.model.Member;
import com.sportsclub.model.RegularMember;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VIPMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration-level unit tests for {@link ClubManager} and {@link DataSeeder},
 * verifying CRUD operations, enrollments, conflict detection, payments, and custom exceptions.
 */
class ClubManagerTest {

    private ClubManager manager;

    @BeforeEach
    void setUp() {
        manager = new ClubManager();
    }

    @Test
    void dataSeeder_populatesAllEntitiesWithoutConflicts() {
        DataSeeder.seed(manager);

        assertEquals(6, manager.getTotalActivitiesCount());
        assertEquals(5, manager.getTotalMembersCount());
        assertEquals(4, manager.getTotalCoachesCount());
        assertEquals(6, manager.getTotalSchedulesCount());
        assertEquals(4, manager.getTotalPaymentsCount());
        assertEquals(10, manager.getTotalEnrollmentsCount());
        assertTrue(manager.getTotalRevenue() > 0);
    }

    @Test
    void addActivity_duplicateId_throwsDuplicateIdException() throws Exception {
        manager.addActivity(new TeamSport(101, "Football", 400, 20, 11, "Pitch 1"));

        assertThrows(DuplicateIdException.class, () ->
                manager.addActivity(new TeamSport(101, "Handball", 300, 14, 7, "Court 2")));
    }

    @Test
    void enrollMember_happyPathAndActivityFullException() throws Exception {
        SportsActivity smallActivity = new TeamSport(10, "Mini Football", 300, 1, 5, "Court 1");
        Member m1 = new RegularMember(1, "Ali", "ali@example.com", "01011111111");
        Member m2 = new VIPMember(2, "Sara", "sara@example.com", "01022222222", 0.20, true);

        manager.addActivity(smallActivity);
        manager.addMember(m1);
        manager.addMember(m2);

        manager.enrollMemberInActivity(1, 10);
        assertTrue(smallActivity.isBookedBy(1));
        assertEquals(0, smallActivity.getAvailableSpots());
        assertEquals(1, m1.getActivitiesCount());

        assertThrows(ActivityFullException.class, () -> manager.enrollMemberInActivity(2, 10));
    }

    @Test
    void removeMember_cascadesAndFreesBookedSpots() throws Exception {
        DataSeeder.seed(manager);
        SportsActivity football = manager.findActivityById(101);
        assertTrue(football.isBookedBy(1));

        manager.removeMember(1);

        assertFalse(football.isBookedBy(1));
        assertThrows(EntityNotFoundException.class, () -> manager.findMemberById(1));
    }

    @Test
    void addSchedule_overlappingLocationOrCoach_throwsScheduleConflictException() throws Exception {
        manager.addActivity(new TeamSport(101, "Football", 400, 20, 11, "Pitch 1"));
        manager.addActivity(new TeamSport(102, "Handball", 350, 14, 7, "Court 2"));
        manager.addCoach(new Coach(201, "Coach A", "a@club.com", "01011111111", "Football", 10000, 5));
        manager.addCoach(new Coach(202, "Coach B", "b@club.com", "01022222222", "Handball", 9000, 4));

        manager.addSchedule(new Schedule(1, 101, 201, "Monday", "14:00", "16:00", "Main Hall"));

        // Same location overlapping time (different coach)
        assertThrows(ScheduleConflictException.class, () ->
                manager.addSchedule(new Schedule(2, 102, 202, "Monday", "15:00", "17:00", "Main Hall")));

        // Same coach overlapping time (different location)
        assertThrows(ScheduleConflictException.class, () ->
                manager.addSchedule(new Schedule(3, 102, 201, "Monday", "15:30", "16:30", "Court 2")));

        // Back-to-back session (16:00 - 18:00) should succeed
        assertDoesNotThrow(() ->
                manager.addSchedule(new Schedule(4, 102, 201, "Monday", "16:00", "18:00", "Main Hall")));
    }

    @Test
    void recordPayment_validAndInvalidCases() throws Exception {
        Member vip = new VIPMember(1, "Nour", "nour@example.com", "01033333333", 0.25, true);
        manager.addMember(vip);

        CashPayment cash = new CashPayment(1, "Nour", "Swimming", 400.0, 25.0, 350.0);
        manager.recordPayment(cash);

        assertEquals("PAID", cash.getStatus());
        assertEquals(300.0, cash.getFinalAmount(), 0.001);
        assertEquals(50.0, cash.getChange(), 0.001);
        assertEquals(300.0, manager.getTotalRevenue(), 0.001);

        // Re-processing an already paid payment must fail
        assertThrows(PaymentFailedException.class, () -> manager.recordPayment(cash));

        // Recording a payment for a non-existent member must fail
        CardPayment ghostPayment = new CardPayment(999, "Ghost", "Tennis", 500.0, 0.0,
                "Ghost", "4111222233334444", "123");
        assertThrows(EntityNotFoundException.class, () -> manager.recordPayment(ghostPayment));
    }

    @Test
    void addNullEntities_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> manager.addActivity(null));
        assertThrows(InvalidInputException.class, () -> manager.addMember(null));
        assertThrows(InvalidInputException.class, () -> manager.addCoach(null));
        assertThrows(InvalidInputException.class, () -> manager.addSchedule(null));
        assertThrows(InvalidInputException.class, () -> manager.recordPayment(null));
    }
}