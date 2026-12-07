package com.kata.bookstore.dto;

import java.util.List;

public record BookResponseDto(Long id, List<BookPriceDto> prices, String author, String title, int stock, 
		String description, String imageUrl) {

}
