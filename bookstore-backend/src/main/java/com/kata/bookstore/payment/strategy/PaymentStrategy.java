package com.kata.bookstore.payment.strategy;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.enumeration.PaymentProvider;

public interface PaymentStrategy {

    PaymentProvider getProvider();

    PaymentResult initiatePayment(PaymentRequest request);
}
