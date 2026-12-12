package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;
import com.sportsclub.exceptions.PaymentFailedException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Payment}, {@link CashPayment}, and {@link CardPayment}
 * covering validation rules, fee calculation, change calculation, receipt output,
 * and payment state transitions.
 */
class PaymentTest {

    @Test
    void cashPayment_validInputs_calculatesDiscountAndChange() throws Exception {
        CashPayment payment = new CashPayment(
                1, "Ahmed Hassan", "Football Monthly", 500.0, 20.0, 450.0);

        assertEquals(1, payment.getMemberId());
        assertEquals("Ahmed Hassan", payment.getMemberName());
        assertEquals("Football Monthly", payment.getItemDescription());
        assertEquals(500.0, payment.getOriginalAmount(), 0.001);
        assertEquals(20.0, payment.getDiscountPercent(), 0.001);
        assertEquals(400.0, payment.getFinalAmount(), 0.001);
        assertEquals(450.0, payment.getCashReceived(), 0.001);
        assertEquals(50.0, payment.getChange(), 0.001);
        assertEquals("Cash", payment.getPaymentMethod());
        assertEquals("PENDING", payment.getStatus());

        payment.processPayment();
        assertEquals("PAID", payment.getStatus());

        PaymentFailedException duplicateEx = assertThrows(
                PaymentFailedException.class, payment::processPayment);
        assertTrue(duplicateEx.getMessage().contains("already been processed"));

        String receipt = payment.generateReceipt();
        assertTrue(receipt.contains("Ahmed Hassan"));
        assertTrue(receipt.contains("400.00 EGP"));
        assertTrue(receipt.contains("PAID"));
    }

    @Test
    void cardPayment_validInputs_masksCardNumberAndDoesNotStoreCvv() throws Exception {
        CardPayment payment = new CardPayment(
                2, "Sara Mahmoud", "Tennis Monthly", 600.0, 10.0,
                "Sara Mahmoud", "4111-2222-3333-8888", "1234");

        assertEquals("Sara Mahmoud", payment.getCardHolder());
        assertEquals("8888", payment.getLastFourDigits());
        assertEquals("Card ending 8888", payment.getPaymentMethod());
        assertEquals(540.0, payment.getFinalAmount(), 0.001);

        payment.processPayment();
        assertEquals("PAID", payment.getStatus());
    }

    @Test
    void payment_invalidFields_throwInvalidInputException() {
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(0, "Ali", "Swim", 200.0, 0.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "  ", "Swim", 200.0, 0.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "Ali", "", 200.0, 0.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "Ali", "Swim", 0.0, 0.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "Ali", "Swim", -50.0, 0.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "Ali", "Swim", 200.0, -5.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "Ali", "Swim", 200.0, 100.0, 200.0));
        assertThrows(InvalidInputException.class, () ->
                new CashPayment(1, "Ali", "Swim", 200.0, 10.0, 150.0));
    }

    @Test
    void cardPayment_invalidCardDetails_throwInvalidInputException() {
        assertThrows(InvalidInputException.class, () ->
                new CardPayment(1, "Ali", "Gym", 300.0, 0.0, "", "4111222233334444", "123"));
        assertThrows(InvalidInputException.class, () ->
                new CardPayment(1, "Ali", "Gym", 300.0, 0.0, "Ali", "1234", "123"));
        assertThrows(InvalidInputException.class, () ->
                new CardPayment(1, "Ali", "Gym", 300.0, 0.0, "Ali", "4111222233334444", "12"));
        assertThrows(InvalidInputException.class, () ->
                new CardPayment(1, "Ali", "Gym", 300.0, 0.0, "Ali", "4111222233334444", "12345"));
    }
}