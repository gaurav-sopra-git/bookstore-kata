package com.kata.bookstore.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.kata.bookstore.enumeration.PaymentProvider;

public record PaymentRequest( UUID orderNumber, BigDecimal amount, String currency, PaymentProvider provider) {

}
