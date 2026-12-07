package com.kata.bookstore.dto;

import com.kata.bookstore.enumeration.PaymentProvider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlaceOrderRequest(@NotBlank @Size(max = 500) String shippingAddress,
		@NotNull PaymentProvider paymentProvider) {

}
