package com.kata.bookstore.dto;

import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.enumeration.PaymentStatus;

public record PaymentResult(
        PaymentProvider provider,
        PaymentStatus status,
        String providerReference) {

    public static PaymentResult pending(PaymentProvider provider) {
        return new PaymentResult(provider, PaymentStatus.PENDING, null);
    }
}
