package com.kata.bookstore.service.impl;

import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.exception.UserNotFoundException;
import com.kata.bookstore.mapper.CartMapper;
import com.kata.bookstore.repository.CartRepository;
import com.kata.bookstore.repository.UserRepository;
import com.kata.bookstore.service.CartService;

public class CartServiceImpl implements CartService{
	
	private final CartRepository cartRepo;
	private final UserRepository userRepo;
	private final CartMapper cartMapper;
	
	public CartServiceImpl(CartRepository cartRepo, UserRepository userRepo, CartMapper cartMapper) {
		this.cartRepo = cartRepo;
		this.userRepo = userRepo;
		this.cartMapper = cartMapper;
	}

	@Override
	public CartDto addItem(Long userId, Long bookId, int quantity) {
		 Cart cart = getOrCreateCart(userId);
		 return cartMapper.toCartDto(cart);
	}
	
	

	@Override
	public CartDto removeItem(Long userId, Long bookId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CartDto updateQuantity(Long userId, Long bookId, int quantity) {
		// TODO Auto-generated method stub
		return null;
	}

	
	private Cart getOrCreateCart(Long userId) {
		return cartRepo.findByUserId(userId)
		.orElseGet(
				() -> cartRepo.save(
						Cart.createNewCart(userRepo.findById(userId)
								.orElseThrow(() -> new UserNotFoundException("User with id {} not found"+userId)))));
	}
}
