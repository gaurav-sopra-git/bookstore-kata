package com.kata.bookstore.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.exception.BusinessException;
import com.kata.bookstore.payment.strategy.PaymentStrategy;
import com.kata.bookstore.service.PaymentService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    private final List<PaymentStrategy> strategies;

    public PaymentServiceImpl(List<PaymentStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    @Override
    public PaymentResult initiatePayment(PaymentRequest request) {
    	log.info("Initiating payment with requested provider {}", request.provider().toString());
        if (request == null || request.provider() == null) {
            throw new BusinessException("Payment provider is required");
        }

        PaymentStrategy strategy = strategies.stream()
                .filter(candidate -> candidate.getProvider() == request.provider())
                .findFirst()
                .orElseThrow(() -> new BusinessException("Unsupported payment provider: " + request.provider()));

        log.info("Selected payment strategy {}", strategy.getClass());
        PaymentResult result = strategy.initiatePayment(request);
        if (result == null || result.status() == null || result.provider() != request.provider()) {
            throw new BusinessException("Payment strategy returned an invalid result");
        }
        log.info("payment processed");
        return result;
    }
}
