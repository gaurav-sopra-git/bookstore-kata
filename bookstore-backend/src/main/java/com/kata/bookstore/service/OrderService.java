package com.kata.bookstore.service;

import java.util.List;
import java.util.UUID;

import com.kata.bookstore.dto.OrderDto;
import com.kata.bookstore.dto.PlaceOrderRequest;

public interface OrderService {
	
	OrderDto placeOrder(String userEmail, PlaceOrderRequest request);

    OrderDto getOrder(String userEmail, UUID orderNumber);

    List<OrderDto> getOrders(String userEmail);


}
