package com.kata.bookstore.dto;

import java.math.BigDecimal;

public record CartItemDto(Long id,  Long bookId, String title, String author, String imageUrl,int quantity, BigDecimal unitPrice,
		BigDecimal lineTotal) {

}



