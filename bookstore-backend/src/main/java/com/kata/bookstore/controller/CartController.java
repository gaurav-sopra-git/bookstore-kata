package com.kata.bookstore.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.security.CustomUserDetails;
import com.kata.bookstore.service.CartService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {
	
	private final CartService cartService;
	
	
	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	public CartDto getCart(@AuthenticationPrincipal CustomUserDetails userDetails) {
		log.info("Fetching cart for user {} ", userDetails.getUsername());
	    return cartService.getCart(userDetails.getUsername());
	}
	
	
	@PostMapping("/add")
	public CartDto addItem(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestParam Long bookId,
			@RequestParam int quantity) {
		String email = userDetails.getUsername();
		log.info("Adding book with id {} in the cart for user {} ", bookId, email);
		return cartService.addItem(email, bookId, quantity);
	}
	
	
	@DeleteMapping("/items/{bookId}")
	public CartDto removeItem(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long bookId) {
		String email = userDetails.getUsername();
		log.info("Removing book with id {} from cart for user {} ", bookId, email);
		return cartService.removeItem(email, bookId);
	}
	
	@PatchMapping("/items/{bookId}")
	public CartDto updateQuantity(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long bookId,
			@RequestParam int quantity) {
		String email = userDetails.getUsername();
		log.info("Updating cart with book with id {} for user {} ", bookId, email);
		return cartService.updateQuantity(email, bookId, quantity);
	}
}
