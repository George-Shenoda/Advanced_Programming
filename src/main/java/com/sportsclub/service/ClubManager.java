package com.sportsclub.service;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.DuplicateIdException;
import com.sportsclub.exceptions.EntityNotFoundException;
import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;
import com.sportsclub.exceptions.ScheduleConflictException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.Member;
import com.sportsclub.model.Payment;
import com.sportsclub.model.Person;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import java.util.ArrayList;
import java.util.List;

/**
 * Central service coordinator managing club activities, members, coaches,
 * enrollments, schedules, and payments.
 */
public class ClubManager {

    private final ArrayList<SportsActivity> activities = new ArrayList<>();
    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Coach> coaches = new ArrayList<>();
    private final ArrayList<Schedule> schedules = new ArrayList<>();
    private final PaymentManager paymentManager = new PaymentManager();

    // =========================================================================
    // Activities Management
    // =========================================================================

    /**
     * Adds a new sports activity to the club.
     *
     * @param activity the activity to register
     * @throws InvalidInputException if {@code activity} is {@code null}
     * @throws DuplicateIdException  if an activity with the same ID already exists
     */
    public void addActivity(SportsActivity activity)
            throws InvalidInputException, DuplicateIdException {
        if (activity == null) {
            throw new InvalidInputException("Activity cannot be null.");
        }
        for (SportsActivity existing : activities) {
            if (existing.getActivityId() == activity.getActivityId()) {
                throw new DuplicateIdException(
                        "Activity with ID #" + activity.getActivityId() + " already exists.");
            }
        }
        activities.add(activity);
    }

    /**
     * Removes an activity by ID and cleans up member registrations and schedules
     * referencing that activity.
     *
     * @param activityId identifier of the activity to remove
     * @throws EntityNotFoundException if no activity matches the given ID
     */
    public void removeActivity(int activityId) throws EntityNotFoundException {
        SportsActivity target = findActivityById(activityId);
        activities.remove(target);

        for (Member member : members) {
            member.removeActivityId(activityId);
        }
        schedules.removeIf(schedule -> schedule.getActivityId() == activityId);
    }

    /**
     * Finds a sports activity by its unique ID.
     *
     * @param activityId identifier to look up
     * @return the matching {@link SportsActivity}
     * @throws EntityNotFoundException if no activity matches the given ID
     */
    public SportsActivity findActivityById(int activityId) throws EntityNotFoundException {
        for (SportsActivity activity : activities) {
            if (activity.getActivityId() == activityId) {
                return activity;
            }
        }
        throw new EntityNotFoundException("Activity not found with ID #" + activityId);
    }

    /**
     * Sorts the club's activities list in-place using {@link GenericSorter}.
     */
    public void sortActivities() {
        GenericSorter.sort(activities);
    }

    /**
     * Returns a defensive copy of all registered activities.
     *
     * @return a new {@link ArrayList} of activities
     */
    public ArrayList<SportsActivity> getActivities() {
        return new ArrayList<>(activities);
    }

    // =========================================================================
    // Members Management
    // =========================================================================

    /**
     * Registers a new club member.
     *
     * @param member the member to add
     * @throws InvalidInputException if {@code member} is {@code null}
     * @throws DuplicateIdException  if a member with the same ID already exists
     */
    public void addMember(Member member) throws InvalidInputException, DuplicateIdException {
        if (member == null) {
            throw new InvalidInputException("Member cannot be null.");
        }
        for (Member existing : members) {
            if (existing.getId() == member.getId()) {
                throw new DuplicateIdException(
                        "Member with ID #" + member.getId() + " already exists.");
            }
        }
        members.add(member);
    }

    /**
     * Removes a member by ID and cancels all of their active activity bookings.
     *
     * @param memberId identifier of the member to remove
     * @throws EntityNotFoundException if no member matches the given ID
     */
    public void removeMember(int memberId) throws EntityNotFoundException {
        Member target = findMemberById(memberId);
        members.remove(target);

        for (SportsActivity activity : activities) {
            if (activity.isBookedBy(memberId)) {
                activity.cancelBooking(memberId);
            }
        }
    }

    /**
     * Finds a club member by their unique ID.
     *
     * @param memberId identifier to look up
     * @return the matching {@link Member}
     * @throws EntityNotFoundException if no member matches the given ID
     */
    public Member findMemberById(int memberId) throws EntityNotFoundException {
        for (Member member : members) {
            if (member.getId() == memberId) {
                return member;
            }
        }
        throw new EntityNotFoundException("Member not found with ID #" + memberId);
    }

    /**
     * Sorts the club's members list in-place using {@link GenericSorter}.
     */
    public void sortMembers() {
        GenericSorter.sort(members);
    }

    /**
     * Returns a defensive copy of all registered members.
     *
     * @return a new {@link ArrayList} of members
     */
    public ArrayList<Member> getMembers() {
        return new ArrayList<>(members);
    }

    // =========================================================================
    // Coaches Management
    // =========================================================================

    /**
     * Registers a new club coach.
     *
     * @param coach the coach to add
     * @throws InvalidInputException if {@code coach} is {@code null}
     * @throws DuplicateIdException  if a coach with the same ID already exists
     */
    public void addCoach(Coach coach) throws InvalidInputException, DuplicateIdException {
        if (coach == null) {
            throw new InvalidInputException("Coach cannot be null.");
        }
        for (Coach existing : coaches) {
            if (existing.getId() == coach.getId()) {
                throw new DuplicateIdException(
                        "Coach with ID #" + coach.getId() + " already exists.");
            }
        }
        coaches.add(coach);
    }

    /**
     * Removes a coach by ID and removes any schedules assigned to that coach.
     *
     * @param coachId identifier of the coach to remove
     * @throws EntityNotFoundException if no coach matches the given ID
     */
    public void removeCoach(int coachId) throws EntityNotFoundException {
        Coach target = findCoachById(coachId);
        coaches.remove(target);
        schedules.removeIf(schedule -> schedule.getCoachId() == coachId);
    }

    /**
     * Finds a club coach by their unique ID.
     *
     * @param coachId identifier to look up
     * @return the matching {@link Coach}
     * @throws EntityNotFoundException if no coach matches the given ID
     */
    public Coach findCoachById(int coachId) throws EntityNotFoundException {
        for (Coach coach : coaches) {
            if (coach.getId() == coachId) {
                return coach;
            }
        }
        throw new EntityNotFoundException("Coach not found with ID #" + coachId);
    }

    /**
     * Sorts the club's coaches list in-place using {@link GenericSorter}.
     */
    public void sortCoaches() {
        GenericSorter.sort(coaches);
    }

    /**
     * Returns a defensive copy of all registered coaches.
     *
     * @return a new {@link ArrayList} of coaches
     */
    public ArrayList<Coach> getCoaches() {
        return new ArrayList<>(coaches);
    }

    /**
     * Returns a combined polymorphic list of all members and coaches,
     * sorted alphabetically via {@link GenericSorter}.
     *
     * @return sorted {@link ArrayList} of all club {@link Person} records
     */
    public ArrayList<Person> getAllPeopleSorted() {
        ArrayList<Person> people = new ArrayList<>();
        people.addAll(members);
        people.addAll(coaches);
        GenericSorter.sort(people);
        return people;
    }

    // =========================================================================
    // Activity Enrollment
    // =========================================================================

    /**
     * Enrolls a member in a sports activity, updating both the activity's booking list
     * and the member's registered activities.
     *
     * @param memberId   identifier of the member
     * @param activityId identifier of the activity
     * @throws EntityNotFoundException if either the member or activity does not exist
     * @throws ActivityFullException   if the activity has no remaining spots
     */
    public void enrollMemberInActivity(int memberId, int activityId)
            throws EntityNotFoundException, ActivityFullException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);

        activity.bookSpot(memberId);
        member.addActivityId(activityId);
    }

    /**
     * Cancels a member's enrollment in a sports activity.
     *
     * @param memberId   identifier of the member
     * @param activityId identifier of the activity
     * @throws EntityNotFoundException if the member, activity, or booking does not exist
     */
    public void cancelMemberEnrollment(int memberId, int activityId)
            throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);

        activity.cancelBooking(memberId);
        member.removeActivityId(activityId);
    }

    // =========================================================================
    // Schedules Management
    // =========================================================================

    /**
     * Adds a new training schedule after verifying that its ID is unique,
     * its linked activity and coach exist, and it does not conflict with existing sessions.
     *
     * @param schedule the schedule to add
     * @throws InvalidInputException     if {@code schedule} is {@code null}
     * @throws DuplicateIdException      if a schedule with the same ID already exists
     * @throws EntityNotFoundException   if the referenced activity or coach does not exist
     * @throws ScheduleConflictException if the session overlaps an existing schedule's location or coach
     */
    public void addSchedule(Schedule schedule)
            throws InvalidInputException, DuplicateIdException,
                   EntityNotFoundException, ScheduleConflictException {
        if (schedule == null) {
            throw new InvalidInputException("Schedule cannot be null.");
        }
        for (Schedule existing : schedules) {
            if (existing.getScheduleId() == schedule.getScheduleId()) {
                throw new DuplicateIdException(
                        "Schedule with ID #" + schedule.getScheduleId() + " already exists.");
            }
        }

        // Verify referenced entities exist before checking conflicts
        findActivityById(schedule.getActivityId());
        findCoachById(schedule.getCoachId());

        for (Schedule existing : schedules) {
            if (existing.conflictsWith(schedule)) {
                throw new ScheduleConflictException(
                        "Schedule conflicts with existing session #" + existing.getScheduleId()
                        + " (" + existing.getDayOfWeek() + " " + existing.getTimeSlot()
                        + " @ " + existing.getLocation() + ").");
            }
        }
        schedules.add(schedule);
    }

    /**
     * Removes a schedule by its unique ID.
     *
     * @param scheduleId identifier of the schedule to remove
     * @throws EntityNotFoundException if no schedule matches the given ID
     */
    public void removeSchedule(int scheduleId) throws EntityNotFoundException {
        Schedule target = findScheduleById(scheduleId);
        schedules.remove(target);
    }

    /**
     * Finds a schedule by its unique ID.
     *
     * @param scheduleId identifier to look up
     * @return the matching {@link Schedule}
     * @throws EntityNotFoundException if no schedule matches the given ID
     */
    public Schedule findScheduleById(int scheduleId) throws EntityNotFoundException {
        for (Schedule schedule : schedules) {
            if (schedule.getScheduleId() == scheduleId) {
                return schedule;
            }
        }
        throw new EntityNotFoundException("Schedule not found with ID #" + scheduleId);
    }

    /**
     * Sorts all schedules chronologically using {@link GenericSorter}.
     */
    public void sortSchedules() {
        GenericSorter.sort(schedules);
    }

    /**
     * Returns a defensive copy of all schedules.
     *
     * @return a new {@link ArrayList} of schedules
     */
    public ArrayList<Schedule> getSchedules() {
        return new ArrayList<>(schedules);
    }

    /**
     * Returns all schedules associated with a specific activity.
     *
     * @param activityId activity identifier to filter by
     * @return matching schedules list
     */
    public ArrayList<Schedule> getSchedulesForActivity(int activityId) {
        ArrayList<Schedule> result = new ArrayList<>();
        for (Schedule schedule : schedules) {
            if (schedule.getActivityId() == activityId) {
                result.add(schedule);
            }
        }
        return result;
    }

    /**
     * Returns all schedules assigned to a specific coach.
     *
     * @param coachId coach identifier to filter by
     * @return matching schedules list
     */
    public ArrayList<Schedule> getSchedulesForCoach(int coachId) {
        ArrayList<Schedule> result = new ArrayList<>();
        for (Schedule schedule : schedules) {
            if (schedule.getCoachId() == coachId) {
                result.add(schedule);
            }
        }
        return result;
    }

    // =========================================================================
    // Payments Integration
    // =========================================================================

    /**
     * Returns the shared {@link PaymentManager} owned by this club manager.
     *
     * @return the club's {@link PaymentManager}
     */
    public PaymentManager getPaymentManager() {
        return paymentManager;
    }

    /**
     * Validates that the paying member exists, processes the payment,
     * and records it in the club's payment history.
     *
     * @param payment the payment to process and record
     * @throws InvalidInputException   if {@code payment} is {@code null}
     * @throws EntityNotFoundException if the referenced member ID does not exist
     * @throws PaymentFailedException  if processing the payment fails
     */
    public void recordPayment(Payment payment)
            throws InvalidInputException, EntityNotFoundException, PaymentFailedException {
        if (payment == null) {
            throw new InvalidInputException("Payment cannot be null.");
        }
        findMemberById(payment.getMemberId());
        paymentManager.processAndRecord(payment);
    }

    /**
     * Returns an unmodifiable snapshot of all recorded payments (newest first).
     *
     * @return list of completed payments
     */
    public List<Payment> getPaymentHistory() {
        return paymentManager.getPaymentHistory();
    }

    /**
     * Returns all recorded payments made by a specific member.
     *
     * @param memberId member identifier to filter by
     * @return matching payments list
     */
    public ArrayList<Payment> getPaymentsByMember(int memberId) {
        return paymentManager.getPaymentsByMember(memberId);
    }

    /**
     * Returns the total revenue collected across all payments in EGP.
     *
     * @return total collected revenue
     */
    public double getTotalRevenue() {
        return paymentManager.getTotalCollected();
    }

    // =========================================================================
    // Dashboard Summary Metrics
    // =========================================================================

    public int getTotalActivitiesCount() {
        return activities.size();
    }

    public int getTotalMembersCount() {
        return members.size();
    }

    public int getTotalCoachesCount() {
        return coaches.size();
    }

    public int getTotalSchedulesCount() {
        return schedules.size();
    }

    public int getTotalPaymentsCount() {
        return paymentManager.getPaymentCount();
    }

    /**
     * Calculates the total number of active member-activity enrollments across all activities.
     *
     * @return total enrollment count
     */
    public int getTotalEnrollmentsCount() {
        int total = 0;
        for (SportsActivity activity : activities) {
            total += activity.getEnrolledCount();
        }
        return total;
    }
}