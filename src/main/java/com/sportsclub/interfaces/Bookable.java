/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.sportsclub.interfaces;

import com.sportsclub.exceptions.ActivityFullException;
import com.sportsclub.exceptions.EntityNotFoundException;

public interface Bookable {

    void bookSpot(int memberId) throws ActivityFullException;

    void cancelBooking(int memberId) throws EntityNotFoundException;

    int getAvailableSpots();

    boolean isBookedBy(int memberId);
}
