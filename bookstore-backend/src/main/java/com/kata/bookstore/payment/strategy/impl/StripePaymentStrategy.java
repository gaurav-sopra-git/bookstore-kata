package com.kata.bookstore.payment.strategy.impl;

import org.springframework.stereotype.Component;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.payment.strategy.PaymentStrategy;

@Component
public class StripePaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentProvider getProvider() {
        return PaymentProvider.STRIPE;
    }

    @Override
    public PaymentResult initiatePayment(PaymentRequest request) {
        // Stripe API integration is intentionally outside the current project scope.
        return PaymentResult.pending(PaymentProvider.STRIPE);
    }
}
