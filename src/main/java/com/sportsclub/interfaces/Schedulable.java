package com.sportsclub.interfaces;

/**
 * Defines time-slot and location properties for schedulable club sessions,
 * along with overlap conflict detection.
 */
public interface Schedulable {

    /**
     * Returns the scheduled day of the week (e.g., {@code "Monday"}).
     *
     * @return day of the week
     */
    String getDayOfWeek();

    /**
     * Returns the session start time in 24-hour {@code "HH:mm"} format (e.g., {@code "14:00"}).
     *
     * @return start time string
     */
    String getStartTime();

    /**
     * Returns the session end time in 24-hour {@code "HH:mm"} format (e.g., {@code "16:00"}).
     *
     * @return end time string
     */
    String getEndTime();

    /**
     * Returns the venue, court, or room where the session takes place.
     *
     * @return location name
     */
    String getLocation();

    /**
     * Determines whether this schedule overlaps in time and resource with another.
     *
     * @param other another {@code Schedulable} item to compare against
     * @return {@code true} if a scheduling conflict exists; {@code false} otherwise
     */
    boolean conflictsWith(Schedulable other);
}