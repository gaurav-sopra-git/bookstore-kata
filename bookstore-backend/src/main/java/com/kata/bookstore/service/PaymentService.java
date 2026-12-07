package com.kata.bookstore.service;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;

public interface PaymentService {

	 PaymentResult initiatePayment(PaymentRequest request);
}
