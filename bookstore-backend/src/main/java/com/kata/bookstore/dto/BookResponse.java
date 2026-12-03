package com.kata.bookstore.dto;

import java.util.List;

public record BookResponse( List<BookPriceDto> price, String author, String title, int stock, 
		String description, String imageUrl) {

}
