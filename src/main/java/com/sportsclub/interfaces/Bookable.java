package com.sportsclub.interfaces;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.EntityNotFoundException;

/**
 * Defines booking operations for club entities with limited capacity
 * (such as sports activities).
 */
public interface Bookable {

    /**
     * Reserves a spot for the specified member.
     *
     * @param memberId positive identifier of the member to book
     * @throws ActivityFullException if no available spots remain
     */
    void bookSpot(int memberId) throws ActivityFullException;

    /**
     * Cancels an existing booking for the specified member.
     *
     * @param memberId identifier of the member whose booking is being cancelled
     * @throws EntityNotFoundException if the member is not currently booked
     */
    void cancelBooking(int memberId) throws EntityNotFoundException;

    /**
     * Returns the number of remaining open spots.
     *
     * @return available spot count
     */
    int getAvailableSpots();

    /**
     * Checks whether the specified member currently holds a booking.
     *
     * @param memberId identifier of the member to check
     * @return {@code true} if the member is booked; {@code false} otherwise
     */
    boolean isBookedBy(int memberId);
}