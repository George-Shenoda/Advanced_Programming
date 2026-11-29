// 1. ActivityFullException.java
package com.sportsclub.exceptions;

public class ActivityFullException extends Exception {
    public ActivityFullException(String message) {
        super(message);
    }
}