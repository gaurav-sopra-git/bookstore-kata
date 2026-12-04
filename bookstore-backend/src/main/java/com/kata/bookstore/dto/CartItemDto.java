package com.kata.bookstore.dto;

import java.math.BigDecimal;

public record CartItemDto(Long id, BookResponseDto book, int quantity, BigDecimal unitPrice,
		BigDecimal lineTotal) {

}



