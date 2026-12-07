package com.kata.bookstore.service;

import com.kata.bookstore.dto.CartDto;

public interface CartService {
	
	
	CartDto addItem(String userEmail, Long bookId, int quantity);
	
	CartDto removeItem(String userEmail, Long bookId);
	
	CartDto updateQuantity(String userEmail, Long bookId, int quantity);

	CartDto getCart(String userEmail);
	
	

}
