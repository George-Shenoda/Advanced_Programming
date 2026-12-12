package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.interfaces.Schedulable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Represents a scheduled training session linking a {@link SportsActivity}
 * and a {@link Coach} to a specific day, time slot, and venue.
 */
public class Schedule implements Schedulable, Comparable<Schedule> {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private int scheduleId;
    private int activityId;
    private int coachId;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;

    /**
     * Constructs a new {@code Schedule} after validating all fields.
     *
     * @param scheduleId unique positive schedule identifier
     * @param activityId positive identifier of the scheduled activity
     * @param coachId    positive identifier of the assigned coach
     * @param dayOfWeek  day name (e.g., {@code "Monday"})
     * @param startTime  session start time in 24-hour {@code "HH:mm"} format (e.g., {@code "14:00"})
     * @param endTime    session end time in 24-hour {@code "HH:mm"} format (must be after start time)
     * @param location   court, field, or room name (must not be blank)
     * @throws InvalidInputException if any argument fails validation
     */
    public Schedule(int scheduleId, int activityId, int coachId,
                    String dayOfWeek, String startTime, String endTime,
                    String location) throws InvalidInputException {
        setScheduleId(scheduleId);
        setActivityId(activityId);
        setCoachId(coachId);
        setDayOfWeek(dayOfWeek);
        setTimeSlot(startTime, endTime);
        setLocation(location);
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public int getActivityId() {
        return activityId;
    }

    public int getCoachId() {
        return coachId;
    }

    @Override
    public String getDayOfWeek() {
        String lower = dayOfWeek.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    @Override
    public String getStartTime() {
        return startTime.format(TIME_FORMAT);
    }

    @Override
    public String getEndTime() {
        return endTime.format(TIME_FORMAT);
    }

    @Override
    public String getLocation() {
        return location;
    }

    /**
     * Returns the formatted time range (e.g., {@code "14:00 - 16:00"}) for UI tables.
     *
     * @return formatted time slot string
     */
    public String getTimeSlot() {
        return getStartTime() + " - " + getEndTime();
    }

    public final void setScheduleId(int scheduleId) throws InvalidInputException {
        if (scheduleId <= 0) {
            throw new InvalidInputException("Schedule ID must be greater than 0.");
        }
        this.scheduleId = scheduleId;
    }

    public final void setActivityId(int activityId) throws InvalidInputException {
        if (activityId <= 0) {
            throw new InvalidInputException("Activity ID must be greater than 0.");
        }
        this.activityId = activityId;
    }

    public final void setCoachId(int coachId) throws InvalidInputException {
        if (coachId <= 0) {
            throw new InvalidInputException("Coach ID must be greater than 0.");
        }
        this.coachId = coachId;
    }

    public final void setDayOfWeek(String dayOfWeek) throws InvalidInputException {
        if (dayOfWeek == null || dayOfWeek.isBlank()) {
            throw new InvalidInputException("Day of week cannot be empty.");
        }
        try {
            this.dayOfWeek = DayOfWeek.valueOf(dayOfWeek.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidInputException(
                    "Invalid day of week: '" + dayOfWeek + "'. Use a full day name (e.g., Monday).", ex);
        }
    }

    /**
     * Updates both start and end times together so shifting a session to a new slot
     * is validated atomically.
     *
     * @param startTime start time in {@code "HH:mm"} format
     * @param endTime   end time in {@code "HH:mm"} format (must be strictly after {@code startTime})
     * @throws InvalidInputException if either time is malformed or {@code endTime} is not after {@code startTime}
     */
    public final void setTimeSlot(String startTime, String endTime) throws InvalidInputException {
        LocalTime parsedStart = parseTime(startTime, "Start time");
        LocalTime parsedEnd = parseTime(endTime, "End time");
        if (!parsedEnd.isAfter(parsedStart)) {
            throw new InvalidInputException("End time must be after start time.");
        }
        this.startTime = parsedStart;
        this.endTime = parsedEnd;
    }

    public final void setStartTime(String startTime) throws InvalidInputException {
        LocalTime parsedStart = parseTime(startTime, "Start time");
        if (this.endTime != null && !parsedStart.isBefore(this.endTime)) {
            throw new InvalidInputException("Start time must be before end time.");
        }
        this.startTime = parsedStart;
    }

    public final void setEndTime(String endTime) throws InvalidInputException {
        LocalTime parsedEnd = parseTime(endTime, "End time");
        if (this.startTime != null && !parsedEnd.isAfter(this.startTime)) {
            throw new InvalidInputException("End time must be after start time.");
        }
        this.endTime = parsedEnd;
    }

    public final void setLocation(String location) throws InvalidInputException {
        if (location == null || location.isBlank()) {
            throw new InvalidInputException("Location cannot be empty.");
        }
        this.location = location.trim();
    }

    private static LocalTime parseTime(String time, String fieldLabel) throws InvalidInputException {
        if (time == null || time.isBlank()) {
            throw new InvalidInputException(fieldLabel + " cannot be empty.");
        }
        try {
            return LocalTime.parse(time.trim(), TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new InvalidInputException(
                    fieldLabel + " must follow 24-hour 'HH:mm' format (e.g., 14:00).", ex);
        }
    }

    /**
     * Checks whether this session overlaps with another {@link Schedulable} on the same day
     * at the same location or (when comparing two {@code Schedule} objects) for the same coach.
     * Back-to-back sessions (e.g., 14:00–16:00 and 16:00–18:00) do not conflict.
     *
     * @param other another schedulable session to compare against
     * @return {@code true} if a time and resource conflict exists; {@code false} otherwise
     */
    @Override
    public boolean conflictsWith(Schedulable other) {
        if (other == null || other.getDayOfWeek() == null) {
            return false;
        }
        if (!getDayOfWeek().equalsIgnoreCase(other.getDayOfWeek().trim())) {
            return false;
        }

        LocalTime otherStart;
        LocalTime otherEnd;
        try {
            otherStart = LocalTime.parse(other.getStartTime().trim(), TIME_FORMAT);
            otherEnd = LocalTime.parse(other.getEndTime().trim(), TIME_FORMAT);
        } catch (NullPointerException | DateTimeParseException ex) {
            return false;
        }

        boolean timesOverlap = this.startTime.isBefore(otherEnd) && otherStart.isBefore(this.endTime);
        if (!timesOverlap) {
            return false;
        }

        boolean sameLocation = other.getLocation() != null
                && this.location.equalsIgnoreCase(other.getLocation().trim());
        boolean sameCoach = (other instanceof Schedule otherSchedule)
                && this.coachId == otherSchedule.coachId;

        return sameLocation || sameCoach;
    }

    @Override
    public int compareTo(Schedule other) {
        if (other == null) {
            return 1;
        }
        int dayCompare = this.dayOfWeek.compareTo(other.dayOfWeek);
        if (dayCompare != 0) {
            return dayCompare;
        }
        int startCompare = this.startTime.compareTo(other.startTime);
        if (startCompare != 0) {
            return startCompare;
        }
        int endCompare = this.endTime.compareTo(other.endTime);
        return (endCompare != 0) ? endCompare : Integer.compare(this.scheduleId, other.scheduleId);
    }

    @Override
    public String toString() {
        return "#" + scheduleId + " | " + getDayOfWeek() + " " + getTimeSlot()
                + " @ " + location + " (Activity #" + activityId + ", Coach #" + coachId + ")";
    }
}