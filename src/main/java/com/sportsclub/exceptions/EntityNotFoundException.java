// 5. EntityNotFoundException.java
package com.sportsclub.exceptions;

public class EntityNotFoundException extends Exception {
    public EntityNotFoundException(String message) {
        super(message);
    }
}