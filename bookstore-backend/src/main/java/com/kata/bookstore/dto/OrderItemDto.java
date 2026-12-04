package com.kata.bookstore.dto;

import java.math.BigDecimal;

public record OrderItemDto(String bookTitle, String author, BigDecimal unitPrice, int quantity,
		BigDecimal lineTotal) {

}
