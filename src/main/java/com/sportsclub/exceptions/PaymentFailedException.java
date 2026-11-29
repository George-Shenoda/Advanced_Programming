// 3. PaymentFailedException.java
package com.sportsclub.exceptions;

public class PaymentFailedException extends Exception {
    public PaymentFailedException(String message) {
        super(message);
    }
}