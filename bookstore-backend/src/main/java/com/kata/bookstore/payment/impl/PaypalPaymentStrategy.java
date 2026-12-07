package com.kata.bookstore.payment.impl;

import org.springframework.stereotype.Component;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.payment.PaymentStrategy;

@Component
public class PaypalPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentProvider getProvider() {
        return PaymentProvider.PAYPAL;
    }

    @Override
    public PaymentResult initiatePayment(PaymentRequest request) {
        // PayPal API integration is intentionally outside the current project scope.
        return PaymentResult.pending(PaymentProvider.PAYPAL);
    }
}
