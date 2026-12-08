package com.kata.bookstore.service.impl;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.exception.BusinessException;
import com.kata.bookstore.payment.strategy.PaymentStrategy;
import com.kata.bookstore.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final Map<PaymentProvider, PaymentStrategy> strategies;

    public PaymentServiceImpl(List<PaymentStrategy> paymentStrategies) {
        Map<PaymentProvider, PaymentStrategy> strategyMap = new EnumMap<>(PaymentProvider.class);
        for (PaymentStrategy strategy : paymentStrategies) {
            PaymentStrategy previous = strategyMap.put(strategy.getProvider(), strategy);
            if (previous != null) {
                throw new IllegalStateException("Multiple strategies configured for " + strategy.getProvider());
            }
        }
        this.strategies = Map.copyOf(strategyMap);
    }

    @Override
    public PaymentResult initiatePayment(PaymentRequest request) {
        if (request == null || request.provider() == null) {
            throw new BusinessException("Payment provider is required");
        }

        PaymentStrategy strategy = strategies.get(request.provider());
        if (strategy == null) {
            throw new BusinessException("Unsupported payment provider: " + request.provider());
        }

        return strategy.initiatePayment(request);
    }
}
