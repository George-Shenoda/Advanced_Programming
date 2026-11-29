// 2. Payable.java
package com.sportsclub.interfaces;

import com.sportsclub.exceptions.PaymentFailedException;

public interface Payable {
    void processPayment() throws PaymentFailedException;
    double getFinalAmount();
    String generateReceipt();
}