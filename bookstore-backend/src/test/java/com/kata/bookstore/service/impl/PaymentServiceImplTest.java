package com.kata.bookstore.service.impl;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.enumeration.PaymentStatus;
import com.kata.bookstore.payment.strategy.PaymentStrategy;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentStrategy stripeStrategy;

    @Mock
    private PaymentStrategy paypalStrategy;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        when(stripeStrategy.getProvider()).thenReturn(PaymentProvider.STRIPE);
        when(paypalStrategy.getProvider()).thenReturn(PaymentProvider.PAYPAL);
        paymentService = new PaymentServiceImpl(List.of(stripeStrategy, paypalStrategy));
    }

    @Test
    void testInitiatePayment() {
        PaymentRequest request = paymentRequest(PaymentProvider.STRIPE);
        PaymentResult expected = new PaymentResult(PaymentProvider.STRIPE, PaymentStatus.PENDING, null);
        when(stripeStrategy.initiatePayment(request)).thenReturn(expected);

        PaymentResult result = paymentService.initiatePayment(request);

        assertSame(expected, result);
        verify(stripeStrategy).initiatePayment(request);
        verify(paypalStrategy, never()).initiatePayment(request);
    }



    private PaymentRequest paymentRequest(PaymentProvider provider) {
        return new PaymentRequest(UUID.randomUUID(), new BigDecimal("19.99"), "EUR", provider);
    }
}
