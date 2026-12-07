package com.kata.bookstore.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.enumeration.PaymentStatus;
import com.kata.bookstore.exception.BusinessException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentProvider provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(length = 150)
    private String providerReferenceId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public static Payment create(Order order, PaymentProvider provider, BigDecimal amount, String currency) {
        if (order == null || provider == null || amount == null || amount.signum() <= 0
                || currency == null || currency.isBlank()) {
            throw new BusinessException("Valid order and payment details are required");
        }

        Payment payment = new Payment();
        payment.order = order;
        payment.provider = provider;
        payment.status = PaymentStatus.PENDING;
        payment.amount = amount;
        payment.currency = currency;
        payment.createdAt = Instant.now();
        return payment;
    }

    public void markSucceeded(String providerReferenceId) {
        if (status != PaymentStatus.PENDING || providerReferenceId == null || providerReferenceId.isBlank()) {
            throw new BusinessException("A pending payment and provider reference are required");
        }
        this.providerReferenceId = providerReferenceId;
        this.status = PaymentStatus.SUCCEEDED;
    }

    public void markFailed(String providerReferenceId) {
        if (status != PaymentStatus.PENDING) {
            throw new BusinessException("Only pending payments can be marked failed");
        }
        this.providerReferenceId = providerReferenceId;
        this.status = PaymentStatus.FAILED;
    }
}
