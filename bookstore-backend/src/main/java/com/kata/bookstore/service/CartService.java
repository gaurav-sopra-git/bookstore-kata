package com.kata.bookstore.service;

import com.kata.bookstore.dto.CartDto;

public interface CartService {
	
	
	CartDto addItem(Long userId, Long bookId, int quantity);
	
	CartDto removeItem(Long userId, Long bookId);
	
	CartDto updateQuantity(Long userId, Long bookId, int quantity);
	
	

}
