
package com.kata.bookstore.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kata.bookstore.dto.OrderDto;
import com.kata.bookstore.dto.PlaceOrderRequest;
import com.kata.bookstore.security.CustomUserDetails;
import com.kata.bookstore.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	public ResponseEntity<OrderDto> placeOrder(@AuthenticationPrincipal CustomUserDetails userDetails,
			@Valid @RequestBody PlaceOrderRequest request) {
		OrderDto orderDto = orderService.placeOrder(userDetails.getUsername(), request);
		return ResponseEntity.status(HttpStatus.CREATED).body(orderDto);
	}

	@GetMapping
	public List<OrderDto> getOrders(@AuthenticationPrincipal CustomUserDetails userDetails) {
		return orderService.getOrders(userDetails.getUsername());
	}

	@GetMapping("/{orderNumber}")
	public OrderDto getOrder(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable UUID orderNumber) {
		return orderService.getOrder(userDetails.getUsername(), orderNumber);
	}
}
