package com.kata.bookstore.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDto(String orderNumber, String status, BigDecimal totalAmount, String shippingAddress,
		Instant createdAt, List<OrderItemDto> items) {

}
