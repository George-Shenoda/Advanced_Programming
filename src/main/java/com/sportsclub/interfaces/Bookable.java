// 1. Bookable.java
package com.sportsclub.interfaces;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.EntityNotFoundException;

public interface Bookable {
    void bookSpot(int memberId) throws ActivityFullException;
    void cancelBooking(int memberId) throws EntityNotFoundException;
    int getAvailableSpots();
    boolean isBookedBy(int memberId);
}